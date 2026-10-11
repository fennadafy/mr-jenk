package com.buy01.user_service.service;

import java.time.Instant;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.buy01.user_service.dto.LoginResponse;
import com.buy01.user_service.dto.LoginRequest;
import com.buy01.user_service.dto.RegisterRequest;
import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.exception.EmailAlreadyExistsException;
import com.buy01.user_service.exception.InvalidCredentialsException;
import com.buy01.user_service.exception.InvalidRoleException;
import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder encoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtService = jwtService;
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
        } catch (DuplicateKeyException e) {
            throw new EmailAlreadyExistsException(email);
        }
    }

    public LoginResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email).orElseThrow(InvalidCredentialsException::new);

        if (!encoder.matches(req.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds());
    }
}