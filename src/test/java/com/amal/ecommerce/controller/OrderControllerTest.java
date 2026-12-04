package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.OrderStatusHistoryResponseDTO;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.service.OrderService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import com.amal.ecommerce.dto.OrderResponseDTO;


import com.amal.ecommerce.config.SecurityConfig;
import org.springframework.context.annotation.Import;

import com.amal.ecommerce.security.JWTUtil;
import com.amal.ecommerce.service.CustomUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;


import com.amal.ecommerce.entity.OrderStatus;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;


@WebMvcTest(controllers = OrderController.class)
@Import(SecurityConfig.class)
@EnableWebSecurity
public class OrderControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;


    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @Test
    void getOrderStatusHistory_ShouldReturn200_WhenHistoryExists() throws Exception {

        OrderStatusHistoryResponseDTO pending =
                new OrderStatusHistoryResponseDTO(
                        com.amal.ecommerce.entity.OrderStatus.PENDING,
                        LocalDateTime.of(2026, 12, 1, 10, 0)
                );

        OrderStatusHistoryResponseDTO confirmed =
                new OrderStatusHistoryResponseDTO(
                        com.amal.ecommerce.entity.OrderStatus.CONFIRMED,
                        LocalDateTime.of(2026, 12, 2, 10, 0)
                );

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getOrderStatusHistory(6L))
                .thenReturn(List.of(pending, confirmed));

        mockMvc.perform(get("/api/orders/6/history")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[1].status").value("CONFIRMED"));

        verify(orderService, times(1)).getOrderById(6L, 1L);
        verify(orderService, times(1)).getOrderStatusHistory(6L);
    }

    @Test
    void getOrderStatusHistory_ShouldReturn404_WhenOrderDoesNotBelongToUser()
            throws Exception {

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getOrderById(6L, 1L))
                .thenThrow(new ResourceNotFoundException("Order not found"));

        mockMvc.perform(get("/api/orders/6/history")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isNotFound());

        verify(orderService, times(1)).getOrderById(6L, 1L);

        verify(orderService, never()).getOrderStatusHistory(6L);
    }

    @Test
    void getAllOrders_ShouldReturn200_WhenAdminAccesses() throws Exception {

        when(orderService.getAllOrders(any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/orders/all")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(1));

        verify(orderService, times(1))
                .getAllOrders(any(Pageable.class));
    }


    @Test
    void checkout_ShouldReturn200_WhenUserChecksOut() throws Exception {

        OrderResponseDTO response = mock(OrderResponseDTO.class);

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.checkout(1L))
                .thenReturn(response);

        mockMvc.perform(post("/api/orders/checkout")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk());

        verify(orderService).getUserIdByEmail("user@example.com");
        verify(orderService).checkout(1L);
    }

    @Test
    void getUserOrders_ShouldReturn200_WhenOrdersExist() throws Exception {

        OrderResponseDTO response = mock(OrderResponseDTO.class);

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getUserOrders(1L))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/orders")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(orderService).getUserOrders(1L);
    }

    @Test
    void getUserOrders_ShouldReturn200_WhenNoOrdersExist() throws Exception {

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getUserOrders(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/orders")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(orderService).getUserOrders(1L);
    }

    @Test
    void getOrderById_ShouldReturn200_WhenOrderExists() throws Exception {

        OrderResponseDTO response = mock(OrderResponseDTO.class);

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getOrderById(6L, 1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/orders/6")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk());

        verify(orderService).getOrderById(6L, 1L);
    }

    @Test
    void updateOrderStatus_ShouldReturn200_WhenAdminUpdatesStatus()
            throws Exception {

        OrderResponseDTO response = mock(OrderResponseDTO.class);

        when(orderService.updateOrderStatus(6L, OrderStatus.CONFIRMED))
                .thenReturn(response);

        mockMvc.perform(patch("/api/orders/6/status")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .param("status", "CONFIRMED"))
                .andExpect(status().isOk());

        verify(orderService).updateOrderStatus(6L, OrderStatus.CONFIRMED);
    }

    @Test
    void getAllOrders_ShouldReturn200_WhenAscendingSortRequested()
            throws Exception {

        when(orderService.getAllOrders(any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/orders/all")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "createdAt")
                        .param("direction", "asc"))
                .andExpect(status().isOk());

        org.mockito.ArgumentCaptor<Pageable> captor =
                org.mockito.ArgumentCaptor.forClass(Pageable.class);

        verify(orderService).getAllOrders(captor.capture());

        Pageable pageable = captor.getValue();

        org.junit.jupiter.api.Assertions.assertEquals(0, pageable.getPageNumber());
        org.junit.jupiter.api.Assertions.assertEquals(5, pageable.getPageSize());
        org.junit.jupiter.api.Assertions.assertEquals(
                Sort.Direction.ASC,
                pageable.getSort().getOrderFor("createdAt").getDirection()
        );
    }

    @Test
    void handleConstraintViolation_ShouldReturn400() {

        ConstraintViolationException exception =
                new ConstraintViolationException("Invalid pagination parameters", null);

        OrderController controller = new OrderController(orderService);

        ResponseEntity<String> response =
                controller.handleConstraintViolation(exception);

        org.junit.jupiter.api.Assertions.assertEquals(400, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals(
                "Invalid pagination parameters",
                response.getBody()
        );
    }



    @Test
    void getAllOrders_ShouldReturn403_WhenUserAccesses() throws Exception {

        mockMvc.perform(get("/api/orders/all")
                        .with(user("user@example.com").roles("USER")))
                .andExpect(status().isForbidden());

        verify(orderService, never()).getAllOrders(any(Pageable.class));
    }
}
