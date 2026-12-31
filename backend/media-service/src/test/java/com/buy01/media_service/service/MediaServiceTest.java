package com.buy01.media_service.service;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import com.buy01.media_service.dto.responseDTO.MediaResponse;
import com.buy01.media_service.dto.responseDTO.PrREsponse;
import com.buy01.media_service.dto.responseDTO.StoredImage;
import com.buy01.media_service.dto.responseDTO.UserREsponse;
import com.buy01.media_service.exception.AppException;
import com.buy01.media_service.mapper.MediaMapper;
import com.buy01.media_service.model.Media;
import com.buy01.media_service.repository.MediaRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MediaServiceTest {
    // A one-pixel PNG lets Apache Tika inspect real image bytes.
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=");

    // Mockito simulates MongoDB queries and metadata changes.
    private final MediaRepository repository = mock(MediaRepository.class);

    // Mockito supplies the identity of the requesting seller.
    private final UserServiceClient users = mock(UserServiceClient.class);

    // Mockito supplies the product and its registered owner.
    private final ProductServiceClient products = mock(ProductServiceClient.class);

    // Mockito records file operations without connecting to RustFS.
    private final ImageStorageSErvice storage = mock(ImageStorageSErvice.class);

    // The real service validates files and maps metadata with the real mapper.
    private final MediaService service = new MediaService(repository, users, products, new MediaMapper(), storage);

    // Keep the declared type fixed so tests can vary the actual file content.
    private MockMultipartFile upload(byte[] bytes) {
        return new MockMultipartFile("file", "sample.png", "image/png", bytes);
    }

    // Product p1 belongs to seller even when a different user makes the request.
    private void givenRequester(String id) {
        when(users.getUserById(id)).thenReturn(new UserREsponse(id, "Sam", null));
        when(products.getProductBYId("p1")).thenReturn(new PrREsponse("p1", "Lamp", "seller"));
    }

    // Build a stored image record with a known database ID and object path.
    private Media existingImage() {
        var image = new MediaMapper().toEntity("p1", "products/p1/photo", "seller");
        image.setId("img");
        return image;
    }

    // An owner can upload a PNG and receive its saved metadata.
    @Test
    void storesImageForProductOwner() {
        givenRequester("seller");
        var file = upload(PNG);
        when(storage.uploadIMage(eq(file), startsWith("products/p1/"))).thenReturn("products/p1/photo");
        when(repository.save(any(Media.class))).thenAnswer(call -> {
            Media image = call.getArgument(0);
            image.setId("img");
            return image;
        });

        var result = service.uploadIMages(List.of(file), "p1", "seller");

        assertEquals(List.of(new MediaResponse("img", "products/p1/photo", "p1", "seller")), result);
    }

    // Reject another seller before writing any file or metadata.
    @Test
    void blocksUploadByAnotherSeller() {
        givenRequester("other");
        var error = assertThrows(AppException.class,
                () -> service.uploadIMages(List.of(upload(PNG)), "p1", "other"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        verifyNoInteractions(storage, repository);
    }

    // A disguised text file must invalidate the entire batch, including an earlier valid PNG.
    @Test
    void rejectsBatchContainingFakePngBeforeSaving() {
        givenRequester("seller");
        var fake = upload("plain text".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var error = assertThrows(AppException.class,
                () -> service.uploadIMages(List.of(upload(PNG), fake), "p1", "seller"));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, error.getStatus());
        verifyNoInteractions(storage, repository);
    }

    // Reject a file one byte over the 2 MiB limit before inspecting its type.
    @Test
    void rejectsOversizedAvatar() {
        var file = upload(new byte[2 * 1024 * 1024 + 1]);
        var error = assertThrows(AppException.class, () -> service.uploadAvatar(file, "seller"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(storage, repository);
    }

    // Empty uploads must leave the current avatar untouched.
    @Test
    void rejectsEmptyAvatar() {
        var error = assertThrows(AppException.class, () -> service.uploadAvatar(upload(new byte[0]), "seller"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(storage, repository);
    }

    // Save the replacement avatar before deleting the previous file and its record.
    @Test
    void replacesAvatarBeforeRemovingOldOne() {
        var old = new MediaMapper().toEntity(null, "avatars/seller/old", "seller");
        var file = upload(PNG);
        when(repository.findByOwnerIdAndProductIdIsNull("seller")).thenReturn(Optional.of(old));
        when(storage.uploadIMage(eq(file), startsWith("avatars/seller/"))).thenReturn("avatars/seller/new");
        when(repository.save(any(Media.class))).thenAnswer(call -> {
            Media avatar = call.getArgument(0);
            avatar.setId("new");
            return avatar;
        });

        var result = service.uploadAvatar(file, "seller");

        assertEquals("/api/media/images/new/content", result.url());
        var order = inOrder(storage, repository);
        order.verify(storage).uploadIMage(eq(file), startsWith("avatars/seller/"));
        order.verify(repository).save(argThat(m -> "avatars/seller/new".equals(m.getImagePath())));
        order.verify(storage).deleteImage(old.getImagePath());
        order.verify(repository).delete(old);
    }

    // Use the detected image type even if storage reports a generic content type.
    @Test
    void detectsDownloadedPngFromBytes() {
        when(repository.findById("img")).thenReturn(Optional.of(existingImage()));
        when(storage.downloadImage("products/p1/photo")).thenReturn(new StoredImage(PNG, "application/octet-stream"));

        var result = service.getImageContent("img");

        assertEquals("image/png", result.contentType());
        assertArrayEquals(PNG, result.bytes());
    }

    // A different seller cannot delete the owner's files or metadata.
    @Test
    void blocksDeletionByAnotherSeller() {
        givenRequester("other");
        var error = assertThrows(AppException.class, () -> service.deleteImages("p1", List.of("img"), "other"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        verifyNoInteractions(storage, repository);
    }

    // A missing ID must prevent partial deletion of the images that were found.
    @Test
    void rejectsDeletionWhenOneImageIsMissing() {
        givenRequester("seller");
        var ids = List.of("img", "missing");
        when(repository.findByProductIdAndIdIn("p1", ids)).thenReturn(List.of(existingImage()));

        var error = assertThrows(AppException.class, () -> service.deleteImages("p1", ids, "seller"));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
        verifyNoInteractions(storage);
        verify(repository).findByProductIdAndIdIn("p1", ids);
        verifyNoMoreInteractions(repository);
    }

    // Trim and deduplicate IDs so the owner deletes each file only once.
    @Test
    void deletesFileOnceBeforeRemovingMetadata() {
        givenRequester("seller");
        var images = List.of(existingImage());
        when(repository.findByProductIdAndIdIn("p1", List.of("img"))).thenReturn(images);

        service.deleteImages("p1", List.of(" img ", "img", " "), "seller");

        var order = inOrder(storage, repository);
        order.verify(storage).deleteImage("products/p1/photo");
        order.verify(repository).deleteAll(images);
        verifyNoMoreInteractions(storage);
    }
}
