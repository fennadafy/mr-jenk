package com.buy01.product_service.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.requestDTO.UpdatePrDTO;
import com.buy01.product_service.dto.responseDTO.MediaResponse;
import com.buy01.product_service.dto.responseDTO.OwnerData;
import com.buy01.product_service.event.ProductEventPublisher;
import com.buy01.product_service.exception.AppException;
import com.buy01.product_service.mapper.ProductMapper;
import com.buy01.product_service.model.Product;
import com.buy01.product_service.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    // The seller who owns the sample products.
    private static final OwnerData OWNER = new OwnerData("seller", "Sam", "sam@example.test", "SELLER", null);

    // A different seller used to test ownership restrictions.
    private static final OwnerData OTHER = new OwnerData("other", "Ali", "ali@example.test", "SELLER", null);

    // An image linked to product p1 so we can check which product receives it.
    private static final MediaResponse IMAGE = new MediaResponse("img", "/lamp.png", "p1", OWNER.id());

    // A dummy authorization header passed to the Media Service client.
    private static final String AUTH = "Bearer test";

    // Mockito simulates MongoDB reads, saves and deletions through the repository.
    private final ProductRepository repository = mock(ProductRepository.class);

    // Mockito supplies seller details without contacting User Service.
    private final UserServiceClient users = mock(UserServiceClient.class);

    // Mockito simulates image lookups, uploads, upload failures and deletions.
    private final MediaServiceClient media = mock(MediaServiceClient.class);

    // Mockito records deletion events so we can verify publication without Kafka.
    private final ProductEventPublisher events = mock(ProductEventPublisher.class);

    // The real ProductService runs the business logic and the real ProductMapper converts the data.
    private final ProductService service = new ProductService(repository, new ProductMapper(), users, media, events);

    // Build a fresh creation request with a known name, price and quantity.
    private NewPrDTO request() {
        var request = new NewPrDTO();
        request.setName("Desk lamp");
        request.setPrice(BigDecimal.TEN);
        request.setQuantity(5);
        return request;
    }

    // Build a product as it would appear after saving, with an ID and an owner.
    private Product product(String id) {
        var product = new ProductMapper().toEntity(request());
        product.setId(id);
        product.setUserId(OWNER.id());
        return product;
    }

    // Creating a product without images should set its owner and timestamp and skip the Media Service.
    @Test
    void createsProductForAuthenticatedSellerWithoutImages() {
        when(users.getUserInfo(OWNER.id())).thenReturn(OWNER);
        when(repository.save(any(Product.class))).thenAnswer(call -> {
            Product saved = call.getArgument(0);
            saved.setId("p1");
            return saved;
        });

        var result = service.createProduct(request(), OWNER.id(), List.of(), AUTH);

        verify(repository).save(argThat(p -> OWNER.id().equals(p.getUserId()) && p.getCreatedAt() != null));
        assertEquals("p1", result.id());
        assertEquals("Desk lamp", result.name());
        assertEquals(BigDecimal.TEN, result.price());
        assertTrue(result.media().isEmpty());
        verifyNoInteractions(media);
    }

    // If an upload fails, delete the saved product and propagate the original error.
    @Test
    void removesSavedProductAndPropagatesUploadFailure() {
        var files = List.of(mock(MultipartFile.class));
        var failure = new IllegalStateException("Upload failed");
        when(users.getUserInfo(OWNER.id())).thenReturn(OWNER);
        when(repository.save(any(Product.class))).thenReturn(product("p1"));
        when(media.uploadImages(files, "p1", AUTH)).thenThrow(failure);

        var error = assertThrows(IllegalStateException.class,
                () -> service.createProduct(request(), OWNER.id(), files, AUTH));

        assertSame(failure, error);
        var order = inOrder(repository, media);
        order.verify(repository).save(any(Product.class));
        order.verify(media).uploadImages(files, "p1", AUTH);
        order.verify(repository).deleteById("p1");
    }

    // A product lookup should return the matching seller and images.
    @Test
    void returnsProductWithSellerAndImages() {
        when(repository.findById("p1")).thenReturn(Optional.of(product("p1")));
        when(users.getUserInfo(OWNER.id())).thenReturn(OWNER);
        when(media.getImages("p1")).thenReturn(List.of(IMAGE));

        var result = service.getProduct("p1");

        assertEquals("p1", result.id());
        assertEquals(OWNER.id(), result.ownerId());
        assertEquals(OWNER.name(), result.ownerName());
        assertEquals(List.of(IMAGE), result.media());
    }

    // A missing product should produce a 404 error before any seller or image lookup.
    @Test
    void missingProductReturnsNotFoundWithoutCallingOtherServices() {
        when(repository.findById("missing")).thenReturn(Optional.empty());

        var error = assertThrows(AppException.class, () -> service.getProduct("missing"));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
        verifyNoInteractions(users, media);
    }

    // A negative page number should produce a 400 error before any database query.
    @Test
    void rejectsNegativePageBeforeQueryingProducts() {
        var error = assertThrows(AppException.class, () -> service.getProducts(-1, 2));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(repository, users, media);
    }

    // Fetch a shared seller once and match each product to its own images.
    @Test
    void loadsSellerOnceForSharedProductsAndMatchesImagesByProductId() {
        var page = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(repository.findAll(page)).thenReturn(new PageImpl<>(List.of(product("p1"), product("p2")), page, 3));
        when(users.getSellersInfo(List.of(OWNER.id()))).thenReturn(List.of(OWNER));
        when(media.getImagesByIds(List.of("p1", "p2"))).thenReturn(Map.of("p1", List.of(IMAGE), "p2", List.of()));

        var feed = service.getProducts(0, 2);

        verify(users).getSellersInfo(List.of(OWNER.id()));
        assertTrue(feed.hasNext());
        assertEquals(2, feed.products().size());
        assertEquals(List.of(IMAGE), feed.products().get(0).media());
        assertEquals("p2", feed.products().get(1).id());
        assertTrue(feed.products().get(1).media().isEmpty());
    }

    // The owner can change quantity while keeping the name, price and images.
    @Test
    void ownerCanChangeQuantityWithoutOverwritingOtherFields() {
        var existing = product("p1");
        var update = new UpdatePrDTO();
        update.setQuantity(8);
        when(users.getUserInfo(OWNER.id())).thenReturn(OWNER);
        when(repository.findById("p1")).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        when(media.getImagesByIds(List.of("p1"))).thenReturn(Map.of("p1", List.of(IMAGE)));

        var result = service.updateProduct("p1", OWNER.id(), update, List.of(), List.of(), AUTH);

        verify(repository).save(existing);
        assertEquals(8, result.quantity());
        assertEquals("Desk lamp", result.name());
        assertEquals(BigDecimal.TEN, result.price());
        assertEquals(List.of(IMAGE), result.media());
    }

    // A different seller should receive a 403 error before any product or image changes.
    @Test
    void anotherSellerCannotUpdateProductOrChangeImages() {
        when(users.getUserInfo(OTHER.id())).thenReturn(OTHER);
        when(repository.findById("p1")).thenReturn(Optional.of(product("p1")));
        var files = List.of(mock(MultipartFile.class));

        var error = assertThrows(AppException.class, () -> service.updateProduct(
                "p1", OTHER.id(), new UpdatePrDTO(), files, List.of("img"), AUTH));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        verify(repository, never()).save(any(Product.class));
        verifyNoInteractions(media);
    }

    // Delete the product before publishing its deletion event when the owner requests removal.
    @Test
    void ownerDeletesProductBeforePublishingDeletionEvent() {
        var existing = product("p1");
        when(users.getUserInfo(OWNER.id())).thenReturn(OWNER);
        when(repository.findById("p1")).thenReturn(Optional.of(existing));

        service.deleteProduct("p1", OWNER.id());

        var order = inOrder(repository, events);
        order.verify(repository).delete(existing);
        order.verify(events).publishProductDeleted("p1");
    }

    // A different seller should receive a 403 error without deleting the product or publishing an event.
    @Test
    void anotherSellerCannotDeleteProductOrPublishDeletionEvent() {
        when(users.getUserInfo(OTHER.id())).thenReturn(OTHER);
        when(repository.findById("p1")).thenReturn(Optional.of(product("p1")));

        var error = assertThrows(AppException.class, () -> service.deleteProduct("p1", OTHER.id()));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        verify(repository).findById("p1");
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(events);
    }
}
