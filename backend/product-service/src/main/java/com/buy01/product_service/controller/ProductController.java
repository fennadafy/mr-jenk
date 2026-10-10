package com.buy01.product_service.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.responseDTO.PrResponse;
import com.buy01.product_service.service.ProductService;

import org.springframework.security.core.Authentication;
import com.buy01.product_service.dto.responseDTO.APIresponse;

@RestController
@RequestMapping("/api/miapp/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/create")
    public ResponseEntity<APIresponse<PrResponse>> createProduct(@Valid @RequestBody NewPrDTO newPrDTO,
            Authentication authentication) {
        System.out.println("----------Authenticated=> " + authentication);
        System.out.println("----------Authenticated user=> " + authentication.getName());
        PrResponse productResponse = productService.createProduct(newPrDTO);
        APIresponse<PrResponse> apiResponse = new APIresponse<>("Product created successfully", productResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }
}