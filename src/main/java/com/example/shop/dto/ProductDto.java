package com.example.shop.dto;

import jakarta.validation.constraints.*;
public record ProductDto(
        Long id,
        @NotBlank(message = "Le nom est obligatoire") String name,
        @NotNull(message = "Le prix est obligatoire") @PositiveOrZero(message = "Le prix doit être positif ou nul") Double price,
        @NotNull(message = "La catégorie est obligatoire") @Positive Long categoryId
) {}
