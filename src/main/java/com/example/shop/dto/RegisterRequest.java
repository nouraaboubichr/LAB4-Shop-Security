package com.example.shop.dto;

import jakarta.validation.constraints.*;
public record RegisterRequest(
    @NotBlank @Size(max=50) @Pattern(regexp="[A-Za-z0-9_.-]+") String username,
    @NotBlank @Email @Size(max=100) String email,
    @NotBlank @Size(min=8,max=72) String password,
    String role
) {}
