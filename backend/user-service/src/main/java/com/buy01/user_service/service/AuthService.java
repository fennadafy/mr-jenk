package com.buy01.user_service.service;

import java.time.Instant;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.buy01.user_service.dto.RegisterRequest;
import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.exception.EmailAlreadyExistsException;
import com.buy01.user_service.exception.InvalidRoleException;
import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    public UserResponse register(RegisterRequest req) {

        if (!req.role().equals(Role.SELLER) && !req.role().equals(Role.CLIENT)) {
            throw new InvalidRoleException("Role must be CLIENT or SELLER");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(req.password()));
        user.setRole(req.role());
        user.setCreatedAt(Instant.now());
        try {
            return UserResponse.mapToResponse(userRepository.save(user));
        } catch (DuplicateKeyException e) { // org.springframework.dao.DuplicateKeyException
            throw new EmailAlreadyExistsException(email);
        }
    }
}