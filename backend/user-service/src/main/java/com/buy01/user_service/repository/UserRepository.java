package com.buy01.user_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy01.user_service.model.User;

public interface UserRepository extends MongoRepository<User, String> {
    boolean existsByEmail(String email);
}