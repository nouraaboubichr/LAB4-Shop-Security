package com.example.shop.dto;

import jakarta.validation.constraints.*;
public record OrderItemDto(
        Long id,
        @NotNull(message = "Le produit est obligatoire") @Positive Long productId,
        @NotNull(message = "La quantité est obligatoire") @Min(value = 1, message = "La quantité doit être au moins égale à 1") Integer quantity
) {}
