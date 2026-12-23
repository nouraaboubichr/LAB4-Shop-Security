package com.example.shop.dto;

public record JwtResponse(String token, String tokenType, long expiresIn) {}
