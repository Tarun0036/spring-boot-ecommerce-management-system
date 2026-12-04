
package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.CartItemResponseDTO;
import com.amal.ecommerce.entity.CartItem;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock
    private CartService cartService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CartController controller = new CartController(cartService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void addToCart_shouldReturnOk() throws Exception {

        Product product = mock(Product.class);
        CartItem cartItem = mock(CartItem.class);

        when(cartService.getUserIdByEmail("test@example.com"))
                .thenReturn(1L);

        when(cartService.addToCart(1L, 7L, 2))
                .thenReturn(cartItem);

        when(cartItem.getProduct()).thenReturn(product);
        when(cartItem.getQuantity()).thenReturn(2);

        when(product.getId()).thenReturn(7L);
        when(product.getName()).thenReturn("iPhone");
        when(product.getPrice()).thenReturn(new BigDecimal("1000"));

        mockMvc.perform(post("/api/cart/add")
                        .principal(() -> "test@example.com")
                        .param("productId", "7")
                        .param("quantity", "2"))
                .andExpect(status().isOk());

        verify(cartService).getUserIdByEmail("test@example.com");
        verify(cartService).addToCart(1L, 7L, 2);
    }

    @Test
    void getCart_shouldReturnOk() throws Exception {

        when(cartService.getUserIdByEmail("test@example.com"))
                .thenReturn(1L);

        when(cartService.getCartItems(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/cart")
                        .principal(() -> "test@example.com"))
                .andExpect(status().isOk());

        verify(cartService).getCartItems(1L);
    }

    @Test
    void removeFromCart_shouldReturnSuccessMessage() throws Exception {

        when(cartService.getUserIdByEmail("test@example.com"))
                .thenReturn(1L);

        mockMvc.perform(delete("/api/cart/remove/7")
                        .principal(() -> "test@example.com"))
                .andExpect(status().isOk());

        verify(cartService).removeFromCart(1L, 7L);
    }

    @Test
    void updateCartQuantity_shouldReturnOk() throws Exception {

        CartItemResponseDTO response = new CartItemResponseDTO(
                7L,
                "iPhone",
                new BigDecimal("1000"),
                3,
                new BigDecimal("3000")
        );

        when(cartService.getUserIdByEmail("test@example.com"))
                .thenReturn(1L);

        when(cartService.updateCartQuantity(1L, 7L, 3))
                .thenReturn(response);

        mockMvc.perform(put("/api/cart/update/7")
                        .principal(() -> "test@example.com")
                        .param("quantity", "3"))
                .andExpect(status().isOk());

        verify(cartService).updateCartQuantity(1L, 7L, 3);
    }

    @Test
    void getCartTotal_shouldReturnOk() throws Exception {

        when(cartService.getUserIdByEmail("test@example.com"))
                .thenReturn(1L);

        when(cartService.calculateCartTotal(1L))
                .thenReturn(new BigDecimal("3000"));

        mockMvc.perform(get("/api/cart/total")
                        .principal(() -> "test@example.com"))
                .andExpect(status().isOk());

        verify(cartService).calculateCartTotal(1L);
    }
}
