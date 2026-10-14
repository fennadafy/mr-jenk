package com.buy01.user_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.buy01.user_service.dto.UpdateProfileRequest;
import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.exception.UserNotFoundException;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getSellerInfo(String userId) {
        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        return UserResponse.mapToResponse(user);
    }

    public List<UserResponse> getSellersInfo(List<String> ids) {
        return userRepository.findAllById(ids)
                .stream()
                .map(UserResponse::mapToResponse)
                .toList();
    }

    public UserResponse update(UpdateProfileRequest req ,  String userId){
        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        user.setName(req.name().trim());
        return UserResponse.mapToResponse(userRepository.save(user));
    }
}