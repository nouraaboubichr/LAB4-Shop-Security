package com.example.shop.dto;

import jakarta.validation.constraints.*;
import java.util.List;
public record OrderRequest(@NotEmpty @Size(max=100) List<@NotNull @Positive Long> productIds) {}
