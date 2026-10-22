package com.buy01.product_service.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;

import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.requestDTO.UpdatePrDTO;
import com.buy01.product_service.dto.responseDTO.PrResponse;
import com.buy01.product_service.service.ProductService;

import org.springframework.security.core.Authentication;
import com.buy01.product_service.dto.responseDTO.APIresponse;
import com.buy01.product_service.dto.responseDTO.PrFeedResponse;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/miapp/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIresponse<PrResponse>> createProduct(@RequestPart("product") @Valid NewPrDTO newPrDTO,
            @RequestPart(value = "files", required = false) List<MultipartFile> files, Authentication auth,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorisation) {
        // System.out.println("----------Authenticated=> " + auth);
        // System.out.println("----------Authenticated user=> " + auth.getName());
        String ownerId = auth.getName();
        PrResponse productResponse = productService.createProduct(newPrDTO, ownerId, files, authorisation);
        APIresponse<PrResponse> apiResponse = new APIresponse<>("Product created successfully", productResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{prID}")
    public ResponseEntity<APIresponse<PrResponse>> getProduct(@PathVariable String prID) {
        PrResponse prData = productService.getProduct(prID);
        APIresponse<PrResponse> apiResponse = new APIresponse<>("Product retrieved successfully", prData);
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    public ResponseEntity<APIresponse<PrFeedResponse<PrResponse>>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {

        PrFeedResponse<PrResponse> allPrs = productService.getProducts(page, size);
        APIresponse<PrFeedResponse<PrResponse>> apiResponse = new APIresponse<>("Product retrieved successfully",
                allPrs);

        return ResponseEntity.ok(apiResponse);
    }

    @PatchMapping(value = "/{prID}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    // public ResponseEntity<APIresponse<PrResponse>> updateProduct(@PathVariable
    // String prID, Authentication auth,
    // @Valid @RequestBody UpdatePrDTO updatePrDTO) {
    public ResponseEntity<APIresponse<PrResponse>> updateProduct(@PathVariable String prID, Authentication auth,
            @RequestPart("product") @Valid UpdatePrDTO updatePrDTO,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @RequestPart(value = "filesIds", required = false) List<String> filesIds, @RequestHeader(HttpHeaders.AUTHORIZATION) String authorisation) {

        String authID = auth.getName();
        PrResponse updatedPr = productService.updateProduct(prID, authID, updatePrDTO, files, filesIds, authorisation);
        APIresponse<PrResponse> apiResponse = new APIresponse<>("Product updated successfully", updatedPr);

        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{prID}")
    public ResponseEntity<APIresponse<?>> deleteProduct(@PathVariable String prID, Authentication auth) {
        String authID = auth.getName();
        productService.deleteProduct(prID, authID);
        return ResponseEntity.ok(new APIresponse<>("Product deleted successfully", null));
    }
}