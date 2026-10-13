package com.buy01.media.service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "media")
public class Media {
    @Id
    private String id;
    private String ImagePath;
    private String productID;
    private String ownerID;
}