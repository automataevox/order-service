package com.example.order_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.order_service.domain.Order;
import com.example.order_service.domain.OrderItem;
import com.example.order_service.domain.OrderStatus;
import com.example.order_service.events.OrderCreatedEvent;
import com.example.order_service.events.OrderPaidEvent;
import com.example.order_service.events.OrderShippedEvent;
import com.example.order_service.exceptions.InvalidOrderStateException;
import com.example.order_service.exceptions.OrderNotFoundException;
import com.example.order_service.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, eventPublisher);
    }

    @Test
    void createOrderPersistsAndPublishesEvent() {
        given(orderRepository.save(any(Order.class))).willAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", UUID.randomUUID());
            return saved;
        });

        Order order = orderService.createOrder("customer@example.com", sampleItems());

        assertThat(order.getTotalAmount()).isEqualByComparingTo("25.00");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(eventPublisher).publishEvent(isA(OrderCreatedEvent.class));
    }

    @Test
    void payOrderTransitionsToPaid() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.PENDING);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
        given(orderRepository.save(order)).willReturn(order);

        Order result = orderService.payOrder(orderId);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(eventPublisher).publishEvent(isA(OrderPaidEvent.class));
    }

    @Test
    void payOrderRejectsInvalidState() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.PAID);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.payOrder(orderId))
            .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void shipOrderRequiresPaidStatus() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.PAID);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
        given(orderRepository.save(order)).willReturn(order);

        Order result = orderService.shipOrder(orderId);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.SHIPPED);
        verify(eventPublisher).publishEvent(isA(OrderShippedEvent.class));
    }

    @Test
    void shipOrderRejectsUnpaidOrders() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.PENDING);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.shipOrder(orderId))
            .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void cancelOrderPreventsShippedOrders() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.SHIPPED);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
            .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void cancelOrderIdempotentWhenAlreadyCancelled() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.CANCELLED);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        Order result = orderService.cancelOrder(orderId);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancelOrderCancelsPendingOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = buildOrder(OrderStatus.PENDING);
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
        given(orderRepository.save(order)).willReturn(order);

        Order result = orderService.cancelOrder(orderId);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void getOrderThrowsWhenMissing() {
        UUID orderId = UUID.randomUUID();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(orderId))
            .isInstanceOf(OrderNotFoundException.class);
    }

    private List<OrderItem> sampleItems() {
        return List.of(
            new OrderItem("Widget", 2, new BigDecimal("10.00")),
            new OrderItem("Cable", 1, new BigDecimal("5.00"))
        );
    }

    private Order buildOrder(OrderStatus status) {
        Order order = new Order("customer@example.com", new BigDecimal("10.00"), sampleItems());
        order.assignItemsToOrder();
        order.setStatus(status);
        return order;
    }
}
