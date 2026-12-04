package com.amal.ecommerce.dto;

import com.amal.ecommerce.entity.CartItem;
import com.amal.ecommerce.entity.Product;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartItemResponseDTOTest {

    @Test
    void convertToDTO_shouldConvertCartItemCorrectly() throws Exception {

        Product product = mock(Product.class);
        CartItem cartItem = mock(CartItem.class);

        when(cartItem.getProduct()).thenReturn(product);
        when(product.getId()).thenReturn(7L);
        when(product.getName()).thenReturn("iPhone 17 Pro");
        when(product.getPrice()).thenReturn(new BigDecimal("119999"));
        when(cartItem.getQuantity()).thenReturn(2);

        CartItemResponseDTO instance =
                new CartItemResponseDTO(null, null, null, null, null);

        Method method = CartItemResponseDTO.class
                .getDeclaredMethod("convertToDTO", CartItem.class);

        method.setAccessible(true);

        CartItemResponseDTO result =
                (CartItemResponseDTO) method.invoke(instance, cartItem);

        assertEquals(7L, result.productId());
        assertEquals("iPhone 17 Pro", result.productName());
        assertEquals(new BigDecimal("119999"), result.price());
        assertEquals(2, result.quantity());
        assertEquals(new BigDecimal("239998"), result.subtotal());
    }
}