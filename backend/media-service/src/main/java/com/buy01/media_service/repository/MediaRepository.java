package com.buy01.media_service.repository;

import java.util.List;

import com.buy01.media_service.model.Media;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface MediaRepository extends MongoRepository<Media, String> {
    List<Media> findByProductId(String productId);
}