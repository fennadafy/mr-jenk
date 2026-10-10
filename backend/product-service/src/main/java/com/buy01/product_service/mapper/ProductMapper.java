package com.buy01.product_service.mapper;

import org.springframework.stereotype.Component;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.responseDTO.PrResponse;
import com.buy01.product_service.model.Product;

@Component 
public class ProductMapper {

    public Product toEntity(NewPrDTO newPrDTO) {
        Product pr = new Product();
        pr.setName(newPrDTO.getName());
        pr.setPrice(newPrDTO.getPrice());
        pr.setDescription(newPrDTO.getDescription());
        pr.setQuantity(newPrDTO.getQuantity());
        return pr;
    }

    public PrResponse toDTO(Product product) {
        PrResponse prResponse = new PrResponse();
        prResponse.setId(product.getId());
        prResponse.setName(product.getName());
        prResponse.setPrice(product.getPrice());
        prResponse.setDescription(product.getDescription());
        prResponse.setQuantity(product.getQuantity());
        return prResponse;
    }
}