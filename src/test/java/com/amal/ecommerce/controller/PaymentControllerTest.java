package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.PaymentRequestDTO;
import com.amal.ecommerce.dto.PaymentResponseDTO;
import com.amal.ecommerce.entity.PaymentStatus;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.service.OrderService;
import com.amal.ecommerce.service.PaymentService;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import java.math.BigDecimal;
import java.time.LocalDateTime;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;


@org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest(PaymentController.class)
public class PaymentControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private OrderService orderService;

    @Test
    void processPayment_ShouldReturn200_WhenPaymentIsSuccessful() throws Exception {

        PaymentRequestDTO request =
                new PaymentRequestDTO(1L, "UPI");

        PaymentResponseDTO response =
                new PaymentResponseDTO(
                        1L,
                        1L,
                        new BigDecimal("5000.00"),
                        PaymentStatus.SUCCESS,
                        "UPI",
                        LocalDateTime.now()
                );

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(paymentService.processPayment(request))
                .thenReturn(response);

        mockMvc.perform(post("/api/payments/process")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "orderId": 1,
                                "paymentMethod": "UPI"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(1))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.paymentMethod").value("UPI"));

    }

    @Test
    void processPayment_ShouldReturn200_WhenPaymentFails() throws Exception {

        PaymentResponseDTO response =
                new PaymentResponseDTO(
                        2L,
                        2L,
                        new BigDecimal("3000.00"),
                        PaymentStatus.FAILED,
                        "FAIL",
                        LocalDateTime.now()
                );

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(paymentService.processPayment(any(PaymentRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/payments/process")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "orderId": 2,
                            "paymentMethod": "FAIL"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(2))
                .andExpect(jsonPath("$.status").value("FAILED"));
    }

    @Test
    void getPaymentHistory_ShouldReturn200_WhenHistoryExists() throws Exception {

        PaymentResponseDTO latestPayment =
                new PaymentResponseDTO(
                        6L,
                        5L,
                        new BigDecimal("119999.00"),
                        PaymentStatus.SUCCESS,
                        "UPI",
                        LocalDateTime.now()
                );

        PaymentResponseDTO previousPayment =
                new PaymentResponseDTO(
                        4L,
                        5L,
                        new BigDecimal("119999.00"),
                        PaymentStatus.FAILED,
                        "FAIL",
                        LocalDateTime.now()
                );

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(paymentService.getPaymentHistory(5L))
                .thenReturn(List.of(latestPayment, previousPayment));

        mockMvc.perform(get("/api/payments/order/5/history")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].paymentId").value(6))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].paymentId").value(4))
                .andExpect(jsonPath("$[1].status").value("FAILED"));
    }

    @Test
    void getPaymentHistory_ShouldCheckOrderOwnership() throws Exception {

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getOrderById(5L, 1L))
                .thenThrow(new ResourceNotFoundException("Order not found"));

        mockMvc.perform(get("/api/payments/order/5/history")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isNotFound());

        verify(paymentService, never()).getPaymentHistory(5L);
    }


    @Test
    void getPaymentByOrderId_ShouldReturn200_WhenPaymentExists()
            throws Exception {

        PaymentResponseDTO response = new PaymentResponseDTO(
                6L,
                5L,
                new BigDecimal("119999.00"),
                PaymentStatus.SUCCESS,
                "UPI",
                LocalDateTime.now()
        );

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(paymentService.getPaymentByOrderId(5L))
                .thenReturn(response);

        mockMvc.perform(get("/api/payments/order/5")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(6))
                .andExpect(jsonPath("$.orderId").value(5))
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        verify(orderService).getUserIdByEmail("user@example.com");
        verify(orderService).getOrderById(5L, 1L);
        verify(paymentService).getPaymentByOrderId(5L);
    }

    @Test
    void getPaymentByOrderId_ShouldReturn404_WhenOrderDoesNotBelongToUser()
            throws Exception {

        when(orderService.getUserIdByEmail("user@example.com"))
                .thenReturn(1L);

        when(orderService.getOrderById(5L, 1L))
                .thenThrow(new ResourceNotFoundException("Order not found"));

        mockMvc.perform(get("/api/payments/order/5")
                        .with(user("user@example.com").roles("USER"))
                        .principal(() -> "user@example.com"))
                .andExpect(status().isNotFound());

        verify(orderService).getOrderById(5L, 1L);
        verify(paymentService, never()).getPaymentByOrderId(5L);
    }

}
