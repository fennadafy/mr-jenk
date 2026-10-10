package com.buy01.product_service.service;

import org.springframework.stereotype.Service;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.responseDTO.PrResponse;
import com.buy01.product_service.repository.ProductRepository;
import com.buy01.product_service.mapper.ProductMapper;
import com.buy01.product_service.model.Product;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public PrResponse createProduct(NewPrDTO newPrDTO) {

        Product product = productRepository.save(productMapper.toEntity(newPrDTO));
        return productMapper.toDTO(product);
    }
}