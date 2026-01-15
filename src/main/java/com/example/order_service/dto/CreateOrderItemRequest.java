package com.example.order_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateOrderItemRequest(
    @NotBlank(message = "Product name is required")
    String productName,
    @Positive(message = "Quantity must be greater than zero")
    int quantity,
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
    BigDecimal price
) {}
