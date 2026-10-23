package com.buy01.user_service.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;

public interface UserRepository extends MongoRepository<User, String> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    // Optional<User> findByIdAndRole(String ids, Role role);

    // List<User> findByIdInAndRole(Collection<String> ids, Role role);
}