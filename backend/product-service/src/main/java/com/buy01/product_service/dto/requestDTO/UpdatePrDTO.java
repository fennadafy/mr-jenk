package com.buy01.product_service.dto.requestDTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class UpdatePrDTO {
    @Size(min = 5, max = 20, message = "Name must be between 5 and 20 characters")
    private String name;
    @Size(max = 255, message = "Description must be at most 255 characters")
    private String description;
    @Positive(message = "Price must be a positive number")
    private BigDecimal price;
    @Positive(message = "Quantity must be a positive number")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}