package com.buy01.product_service.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.responseDTO.PrDTO;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/miapp/products")
public class ProductController {

    @PostMapping("/new")
    public ResponseEntity<PrDTO> createProduct(@Valid @RequestBody NewPrDTO newPrDTO,
            Authentication authentication) {
        System.out.println("----------Authenticated=> " + authentication);
        System.out.println("----------Authenticated user=> " + authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(null);
    }
}