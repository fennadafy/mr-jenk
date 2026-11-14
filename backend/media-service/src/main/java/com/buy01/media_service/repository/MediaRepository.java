package com.buy01.media_service.repository;

import java.util.List;
import java.util.Optional;

import com.buy01.media_service.model.Media;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MediaRepository extends MongoRepository<Media, String> {
    List<Media> findByProductId(String productId);

    List<Media> findByProductIdIn(List<String> productIds);

    List<Media> findByProductIdAndIdIn(String productId, List<String> ids);

    Optional<Media> findByOwnerIdAndProductIdIsNull(String ownerId);
}