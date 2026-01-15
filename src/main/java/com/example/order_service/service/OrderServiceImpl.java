package com.example.order_service.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.order_service.domain.Order;
import com.example.order_service.domain.OrderItem;
import com.example.order_service.domain.OrderStatus;
import com.example.order_service.exceptions.InvalidOrderStateException;
import com.example.order_service.exceptions.OrderNotFoundException;
import com.example.order_service.events.OrderCreatedEvent;
import com.example.order_service.events.OrderPaidEvent;
import com.example.order_service.events.OrderShippedEvent;
import com.example.order_service.repository.OrderRepository;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderServiceImpl(OrderRepository orderRepository, ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Order createOrder(String customerEmail, List<OrderItem> items) {
        BigDecimal totalAmount = items.stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Order order = new Order(customerEmail, totalAmount, items);
        order.assignItemsToOrder();

        Order savedOrder = orderRepository.save(order);

        eventPublisher.publishEvent(new OrderCreatedEvent(this, savedOrder.getId()));

        return savedOrder;
    }

    @Override
    public Order payOrder(UUID orderId) {
        Order order = getOrder(orderId);

        if(order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException("Order cannot be paid in its current status.");
        }

        order.markAsPaid();

        Order savedOrder = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderPaidEvent(this, savedOrder.getId()));

        return savedOrder;
    }

    @Override
    public Order shipOrder(UUID orderId) {
        Order order = getOrder(orderId);

        if(order.getStatus() != OrderStatus.PAID) {
            throw new InvalidOrderStateException("Only paid orders can be shipped.");
        }

        order.markAsShipped();

        Order savedOrder = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderShippedEvent(this, savedOrder.getId()));

        return savedOrder;
    }

    @Override
    public Order cancelOrder(UUID orderId) {
        Order order = getOrder(orderId);

        if(order.getStatus() == OrderStatus.SHIPPED) {
            throw new InvalidOrderStateException("Shipped orders cannot be cancelled.");
        }
        if(order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }

        order.markAsCancelled();

        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
