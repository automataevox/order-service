package com.example.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.example.order_service.domain.Order;
import com.example.order_service.domain.OrderStatus;

public record OrderResponse(
    UUID id,
    String customerEmail,
    OrderStatus status,
    BigDecimal totalAmount,
    LocalDateTime createdAt,
    List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems() == null
            ? List.of()
            : order.getItems().stream().map(OrderItemResponse::from).toList();

        return new OrderResponse(
            order.getId(),
            order.getCustomerEmail(),
            order.getStatus(),
            order.getTotalAmount(),
            order.getCreatedAt(),
            itemResponses
        );
    }
}
