
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartItemTest {

    @Test
    void settersAndGetters_ShouldWorkCorrectly() {
        CartItem cartItem = new CartItem();

        Cart cart = new Cart();
        Product product = new Product();

        cartItem.setId(1L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        assertEquals(1L, cartItem.getId());
        assertSame(cart, cartItem.getCart());
        assertSame(product, cartItem.getProduct());
        assertEquals(2, cartItem.getQuantity());
    }

    @Test
    void getters_ShouldReturnNullForUninitializedFields() {
        CartItem cartItem = new CartItem();

        assertNull(cartItem.getId());
        assertNull(cartItem.getCart());
        assertNull(cartItem.getProduct());
        assertNull(cartItem.getQuantity());
    }

    @Test
    void setters_ShouldAllowNullValues() {
        CartItem cartItem = new CartItem();

        cartItem.setId(null);
        cartItem.setCart(null);
        cartItem.setProduct(null);
        cartItem.setQuantity(null);

        assertNull(cartItem.getId());
        assertNull(cartItem.getCart());
        assertNull(cartItem.getProduct());
        assertNull(cartItem.getQuantity());
    }
}
