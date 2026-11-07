package com.buy01.media_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "media")
public class Media {
    @Id
    private String id;

    private String imagePath;
    private String productId;
    private String ownerId;
    private String createdAt;
}