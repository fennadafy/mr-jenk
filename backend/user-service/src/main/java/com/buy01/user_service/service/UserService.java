package com.buy01.user_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.exception.InvalidCredentialsException;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getSellerInfo(String id) {
        // System.out.println("------------------------------------------hey");
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            // System.out.println("-------------USER NOT FOUND");
            throw new InvalidCredentialsException();
        }
        // System.out.println("--------USER IN USR-SERVICE => " + user.get());
        return UserResponse.mapToResponse(user.get());
    }

    public List<UserResponse> getSellersInfo(List<String> ids) {
        return userRepository.findAllById(ids)
                .stream()
                .map(UserResponse::mapToResponse)
                .toList();
    }
}