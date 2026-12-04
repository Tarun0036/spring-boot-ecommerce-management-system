package com.amal.ecommerce.dto;

import com.amal.ecommerce.entity.CartItem;

import java.math.BigDecimal;

public record CartItemResponseDTO(
        Long productId,
        String productName,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal)
{
    private CartItemResponseDTO convertToDTO(CartItem cartItem) {

        BigDecimal price = cartItem.getProduct().getPrice();

        BigDecimal subtotal = price.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
        );

        return new CartItemResponseDTO(
                cartItem.getProduct().getId(),
                cartItem.getProduct().getName(),
                price,
                cartItem.getQuantity(),
                subtotal
        );
    }


}
