package com.example.shop.dto;

import java.time.LocalDateTime;
import java.util.List;
public record OrderDto(Long id, LocalDateTime orderDate, String username, List<OrderItemDto> items) {}
