package com.buy01.user_service.service;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.user_service.client.MediaClient;
import com.buy01.user_service.dto.PublicUserResponse;
import com.buy01.user_service.dto.UpdateProfileRequest;
import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.exception.InvalidAvatarException;
import com.buy01.user_service.exception.InvalidRequestException;
import com.buy01.user_service.exception.UserNotFoundException;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final MediaClient mediaClient;

    public UserService(UserRepository userRepository, MediaClient mediaClient) {
        this.userRepository = userRepository;
        this.mediaClient = mediaClient;
    }

    public PublicUserResponse getUser(String id) {
        User user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);
        return PublicUserResponse.mapToResponse(user);
    }

    public List<PublicUserResponse> getUsers(List<String> ids) {
        if (ids.size() > 50) {
            throw new InvalidRequestException("At most 50 ids per request");
        }
        return userRepository.findAllById(new LinkedHashSet<>(ids))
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

    // ----------------------- MEDIA ------------------------
    public UserResponse updateAvatar(String userId, String token, MultipartFile file) {
        checkIsImage(file);                                                  //  cheap check first

        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);

        String url = mediaClient.upload(readBytes(file), file.getContentType(), token);   //  upload

        user.setAvatar(url);                                                 //  save only after success
        return UserResponse.mapToResponse(userRepository.save(user));
    }

    private void checkIsImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidAvatarException("No file was uploaded");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new InvalidAvatarException("The uploaded file could not be read");
        }
    }
}
