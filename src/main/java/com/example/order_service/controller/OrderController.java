package com.example.order_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.order_service.domain.Order;
import com.example.order_service.domain.OrderItem;
import com.example.order_service.dto.CreateOrderItemRequest;
import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        List<OrderItem> items = request.items().stream()
            .map(OrderController::toOrderItem)
            .toList();

        Order createdOrder = orderService.createOrder(request.customerEmail(), items);
        return OrderResponse.from(createdOrder);
    }

    @PostMapping("/{orderId}/pay")
    public OrderResponse payOrder(@PathVariable UUID orderId) {
        return OrderResponse.from(orderService.payOrder(orderId));
    }

    @PostMapping("/{orderId}/ship")
    public OrderResponse shipOrder(@PathVariable UUID orderId) {
        return OrderResponse.from(orderService.shipOrder(orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable UUID orderId) {
        return OrderResponse.from(orderService.cancelOrder(orderId));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable UUID orderId) {
        return OrderResponse.from(orderService.getOrder(orderId));
    }

    @GetMapping
    public List<OrderResponse> listOrders() {
        return orderService.getAllOrders().stream()
            .map(OrderResponse::from)
            .toList();
    }

    private static OrderItem toOrderItem(CreateOrderItemRequest request) {
        return new OrderItem(request.productName(), request.quantity(), request.price());
    }
}
