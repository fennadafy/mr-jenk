package com.buy01.user_service.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.user_service.dto.PublicUserResponse;
import com.buy01.user_service.dto.UpdateProfileRequest;
import com.buy01.user_service.dto.UserResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import com.buy01.user_service.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userID}")
    public ResponseEntity<PublicUserResponse> getUser(@PathVariable String userID) {
        return ResponseEntity.ok(userService.getUser(userID));
    }

    @PostMapping("/public")
    public ResponseEntity<List<PublicUserResponse>> getUsers(@RequestBody List<String> ids) {
        return ResponseEntity.ok(userService.getUsers(ids));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.getProfile(jwt.getSubject()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> update(@Valid @RequestBody UpdateProfileRequest req,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.update(req, jwt.getSubject()));
    }

    // -------------------------- media -----------------------------
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> uploadAvatar(@RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.updateAvatar(jwt.getSubject(), jwt.getTokenValue(), file));
    }
}