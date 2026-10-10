package com.buy01.product_service.dto.responseDTO;

import java.util.List;
import lombok.Data;

@Data
public class PrResponse {
    private String id;
    private String name;
    private String description;
    private double price;
    private int quantity;
    private String ownerName;
    private String ownerEmail;
    private String ownerAvatar;
    private List<String> media;
}