package com.buy01.user_service.service;

import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.stereotype.Service;

import com.buy01.user_service.dto.PublicUserResponse;
import com.buy01.user_service.dto.UpdateProfileRequest;
import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.exception.InvalidRequestException;
import com.buy01.user_service.exception.UserNotFoundException;
import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public PublicUserResponse getSeller(String id) {
        User user = userRepository.findByIdAndRole(id, Role.SELLER).orElseThrow(UserNotFoundException::new);
        return PublicUserResponse.mapToResponse(user);
    }

    public List<PublicUserResponse> getSellers(List<String> ids) {
        if (ids.size() > 100) {
            throw new InvalidRequestException("At most 100 ids per request");
        }
        return userRepository.findByIdInAndRole(new LinkedHashSet<>(ids), Role.SELLER)
                .stream()
                .map(PublicUserResponse::mapToResponse)
                .toList();
    }

    public UserResponse getProfile(String userId) {
        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        return UserResponse.mapToResponse(user);
    }

    public UserResponse update(UpdateProfileRequest req, String userId) {
        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        user.setName(req.name().trim());
        return UserResponse.mapToResponse(userRepository.save(user));
    }
}