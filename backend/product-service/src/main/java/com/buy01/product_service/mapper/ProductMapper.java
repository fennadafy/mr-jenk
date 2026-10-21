package com.buy01.product_service.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.buy01.product_service.dto.requestDTO.NewPrDTO;
import com.buy01.product_service.dto.responseDTO.MediaResponse;
import com.buy01.product_service.dto.responseDTO.OwnerData;
import com.buy01.product_service.dto.responseDTO.PrResponse;
import com.buy01.product_service.model.Product;

@Component
public class ProductMapper {

    public Product toEntity(NewPrDTO newPrDTO) {
        Product pr = new Product();
        pr.setName(newPrDTO.getName());
        pr.setPrice(newPrDTO.getPrice());
        // PRINT
        pr.setDescription(newPrDTO.getDescription());
        pr.setQuantity(newPrDTO.getQuantity());
        return pr;
    }

    public PrResponse toDTO(Product product, OwnerData owner, List<MediaResponse> media) {
        return new PrResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),

                owner.name(),
                owner.email(),
                owner.avatar(),
                owner.id(),
                media);
    }
}