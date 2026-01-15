package com.example.order_service.events;

import java.util.UUID;

import org.springframework.context.ApplicationEvent;

public class OrderCreatedEvent extends ApplicationEvent {
    private final UUID orderId;

    public OrderCreatedEvent(Object source, UUID orderId) {
        super(source);
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
