package com.buy01.product_service.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PrimitiveIterator;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.responseDTO.MediaResponse;
import com.buy01.product_service.dto.responseDTO.OwnerData;
import com.buy01.product_service.dto.responseDTO.PrFeedResponse;
import com.buy01.product_service.dto.responseDTO.PrResponse;
import com.buy01.product_service.exception.AppException;
import com.buy01.product_service.repository.ProductRepository;
import com.buy01.product_service.mapper.ProductMapper;
import com.buy01.product_service.model.Product;

import lombok.RequiredArgsConstructor;

import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.buy01.product_service.dto.requestDTO.UpdatePrDTO;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final UserServiceClient userServiceClient;
    private final MediaServiceClient mediaServiceClient;

    public PrResponse createProduct(NewPrDTO newPrDTO, String ownerId, List<MultipartFile> files, String auth) {
        System.out.println("================== START CREATIGNG PRODUCT");
        OwnerData ownerData = userServiceClient.getUserInfo(ownerId);
        System.out.println("=================[1] USER DATA");
        // System.out.println("------------OWNER DATA => " + ownerData.getRole());
        // if (!ownerData.getRole().equals("SELLER")) {
        // throw new AppException("ONly sellers can create products. Please register as
        // a seller",
        // HttpStatus.FORBIDDEN);
        // }
        Product pr = productMapper.toEntity(newPrDTO);
        pr.setUserId(ownerId);
        pr.setCreatedAt(Instant.now());

        Product product = productRepository.save(pr);
        // System.out.println("=================[2] PRODUCT SSAVED WITH ID => " +
        // product.getId());

        try {
            List<MediaResponse> mediaREsponse = List.of();
            if (files != null && !files.isEmpty()) {
                // System.out.println("=================[3] START UPLOAD DATA");
                mediaREsponse = mediaServiceClient.uploadImages(files, product.getId(), auth);
                // System.out.println("=================[4] MEDIA UPLOADED");
            }
            return productMapper.toDTO(product, ownerData, mediaREsponse);
        } catch (RuntimeException ex) {
            // System.out.println("========== WE HAVE AN EXECEPTION");
            productRepository.deleteById(product.getId());
            throw ex;
        }
    }

    public PrResponse getProduct(String prID) {
        Optional<Product> pr = productRepository.findById(prID);
        if (pr.isEmpty()) {
            throw new AppException("product not found with di: " + prID, HttpStatus.NOT_FOUND);
        }

        OwnerData seller = userServiceClient.getUserInfo(pr.get().getUserId());
        // System.out.println("SELLER PF THIS PRODUCT IS => " + seller);
        // List<MediaResponse> media = List.of();
        List<MediaResponse> media = mediaServiceClient.getImages(prID);

        return productMapper.toDTO(pr.get(), seller, media);
    }

    private Map<String, OwnerData> getSellersBuID(Page<Product> producrsFeed) {
        List<String> uniqueIds = producrsFeed.getContent().stream()
                .map(Product::getUserId)
                .distinct()
                .toList();
        // System.out.println("------------IDS UN=>" + uniqueIds);
        List<OwnerData> sellers = uniqueIds.isEmpty()
                ? List.of()
                : userServiceClient.getSellersInfo(uniqueIds);
        // System.out.println("------------USER DATA=>" + sellers);

        Map<String, OwnerData> sellersByID = sellers.stream()
                .collect(Collectors.toMap(
                        OwnerData::id,
                        owner -> owner));
        return sellersByID;
    }

    public PrFeedResponse<PrResponse> getProducts(int page, int size) {
        if (page < 0) {
            throw new AppException("page number cannot be negative", HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> producrsFeed = productRepository.findAll(pageable);

        Map<String, OwnerData> sellersByID = getSellersBuID(producrsFeed);

        List<String> productIds = producrsFeed.stream().map(Product::getId).toList();

        Map<String, List<MediaResponse>> imagesByPrIds = mediaServiceClient.getImagesByIds(productIds);

        List<PrResponse> responseProducts = producrsFeed.getContent().stream()
                .map(product -> {
                    OwnerData seller = sellersByID.get(product.getUserId());
                    List<MediaResponse> media = imagesByPrIds.get(product.getId());
                    return productMapper.toDTO(product, seller, media);
                })
                .toList();

        return new PrFeedResponse<>(responseProducts, page, size, producrsFeed.hasNext());
    }

    public PrResponse updateProduct(String prID, String authID, UpdatePrDTO updatePr, List<MultipartFile> files,
            List<String> fileIds, String auth) {
        OwnerData authUser = userServiceClient.getUserInfo(authID);
        Optional<Product> pr = productRepository.findById(prID);

        if (pr.isEmpty()) {
            throw new AppException("Product niot found with id: " + prID, HttpStatus.NOT_FOUND);
        }
        if (!pr.get().getUserId().equals(authUser.id())) {
            throw new AppException("ONly the product owner can update their own product", HttpStatus.FORBIDDEN);
        }
        if (updatePr.getPrice() != null) {
            pr.get().setPrice(updatePr.getPrice());
        }
        if (updatePr.getName() != null) {
            pr.get().setName(updatePr.getName());
        }
        if (updatePr.getDescription() != null) {
            pr.get().setDescription(updatePr.getDescription());
        }
        if (updatePr.getQuantity() != null) {
            pr.get().setQuantity(updatePr.getQuantity());
        }

        Product product = productRepository.save(pr.get());

        if (fileIds != null && !fileIds.isEmpty()) {
            mediaServiceClient.deleteImages(prID, fileIds, auth);
        }

        if (files != null && !files.isEmpty()) {
            mediaServiceClient.uploadImages(files, prID, auth);
        }

        // List<MediaResponse> media = mediaServiceClient.getImagesByIds(List.of(prID))
        // .get(prID);
        Map<String, List<MediaResponse>> imagesMap = mediaServiceClient.getImagesByIds(List.of(prID));

        List<MediaResponse> media = imagesMap.getOrDefault(prID, List.of());

        return productMapper.toDTO(product, authUser, media);
    }

    public void deleteProduct(String prID, String authID) {
        OwnerData authUser = userServiceClient.getUserInfo(authID);

        Optional<Product> pr = productRepository.findById(prID);

        if (pr.isEmpty()) {
            throw new AppException("Product niot found with id: " + prID, HttpStatus.NOT_FOUND);
        }
        if (!pr.get().getUserId().equals(authUser.id())) {
            throw new AppException("ONly the product owner can delete their own product", HttpStatus.FORBIDDEN);
        }

        productRepository.delete(pr.get());
    }
}
