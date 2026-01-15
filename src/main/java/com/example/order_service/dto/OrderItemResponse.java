package com.example.order_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.example.order_service.domain.OrderItem;

public record OrderItemResponse(
    UUID id,
    String productName,
    int quantity,
    BigDecimal price
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
            item.getId(),
            item.getProductName(),
            item.getQuantity(),
            item.getPrice()
        );
    }
}
