package com.buy01.user_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.user_service.dto.UserResponse;
import com.buy01.user_service.service.UserService;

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
}
