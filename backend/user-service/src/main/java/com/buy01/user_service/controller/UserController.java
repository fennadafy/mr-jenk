package com.buy01.user_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.user_service.dto.UpdateProfileRequest;
import com.buy01.user_service.dto.UserResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import com.buy01.user_service.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{userID}")
    public ResponseEntity<UserResponse> getSellerInfo(@PathVariable String userID) {
        UserResponse userResponse = userService.getSellerInfo(userID);
        return ResponseEntity.ok(userResponse);
    }

    @PostMapping("/public")
    public ResponseEntity<List<UserResponse>> getUsersBYIds(@RequestBody List<String> ids) {
        List<UserResponse> userResponse = userService.getSellersInfo(ids);
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.getSellerInfo(jwt.getSubject()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> update(@Valid @RequestBody UpdateProfileRequest req, @AuthenticationPrincipal  Jwt jwt){
        return ResponseEntity.ok(userService.update(req, jwt.getSubject()));
    }
}
