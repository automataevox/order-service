package com.example.order_service.controller;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import com.example.order_service.domain.Order;
import com.example.order_service.domain.OrderItem;
import com.example.order_service.domain.OrderStatus;
import com.example.order_service.dto.CreateOrderItemRequest;
import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.exceptions.RestExceptionHandler;
import com.example.order_service.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(OrderController.class)
@Import(RestExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void createOrderReturnsCreatedEntity() throws Exception {
        Order order = sampleOrder(OrderStatus.PENDING);
        given(orderService.createOrder(eq("customer@example.com"), anyList())).willReturn(order);

        CreateOrderRequest request = new CreateOrderRequest(
            "customer@example.com",
            List.of(new CreateOrderItemRequest("Widget", 2, new BigDecimal("10.00")))
        );

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.customerEmail").value("customer@example.com"))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.items[0].productName").value("Widget"));
    }

    @Test
    void createOrderValidatesRequestPayload() throws Exception {
        String invalidPayload = "{\"customerEmail\":\"not-an-email\",\"items\":[]}";

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidPayload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void payOrderReturnsUpdatedOrder() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order order = sampleOrder(OrderStatus.PAID);
        given(orderService.payOrder(orderId)).willReturn(order);

        mockMvc.perform(post("/orders/" + orderId + "/pay"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    void getOrderReturnsExistingOrder() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order order = sampleOrder(OrderStatus.PENDING);
        given(orderService.getOrder(orderId)).willReturn(order);

        mockMvc.perform(get("/orders/" + orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.customerEmail").value("customer@example.com"));
    }

    private Order sampleOrder(OrderStatus status) {
        Order order = new Order("customer@example.com", new BigDecimal("20.00"), orderItems());
        order.assignItemsToOrder();
        order.setStatus(status);
        ReflectionTestUtils.setField(order, "id", UUID.randomUUID());
        order.getItems().forEach(item -> ReflectionTestUtils.setField(item, "id", UUID.randomUUID()));
        return order;
    }

    private List<OrderItem> orderItems() {
        return List.of(
            new OrderItem("Widget", 1, new BigDecimal("10.00")),
            new OrderItem("Cable", 1, new BigDecimal("10.00"))
        );
    }
}
