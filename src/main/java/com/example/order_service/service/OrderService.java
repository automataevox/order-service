package com.example.order_service.service;

import java.util.List;
import java.util.UUID;

import com.example.order_service.domain.Order;
import com.example.order_service.domain.OrderItem;

public interface OrderService {
    Order createOrder(String customerEmail, List<OrderItem> items);
    Order payOrder(UUID orderId);
    Order shipOrder(UUID orderId);
    Order cancelOrder(UUID orderId);
    Order getOrder(UUID orderId);
    List<Order> getAllOrders();
}