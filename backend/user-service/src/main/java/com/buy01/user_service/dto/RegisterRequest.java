package com.buy01.user_service.dto;

import com.buy01.user_service.model.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
 

public record RegisterRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name is too long")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 254, message = "Email is too long")
    String email,

    @NotBlank(message = "Password is required")
    // @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    String password,

    @NotNull(message = "Role is required")
    Role role
) {}
