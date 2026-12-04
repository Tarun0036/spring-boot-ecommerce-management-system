
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {

    @Test
    void defaultConstructor_ShouldInitializeItems() {
        Cart cart = new Cart();

        assertNotNull(cart.getItems());
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void gettersAndSetters_ShouldWorkCorrectly() {
        Cart cart = new Cart();

        User user = new User();
        LocalDateTime createdAt = LocalDateTime.now();
        List<CartItem> items = new ArrayList<>();

        CartItem cartItem = new CartItem();
        items.add(cartItem);

        cart.setId(1L);
        cart.setUser(user);
        cart.setCreatedAt(createdAt);
        cart.setItems(items);

        assertEquals(1L, cart.getId());
        assertSame(user, cart.getUser());
        assertEquals(createdAt, cart.getCreatedAt());
        assertSame(items, cart.getItems());
        assertEquals(1, cart.getItems().size());
        assertSame(cartItem, cart.getItems().get(0));
    }

    @Test
    void onCreate_ShouldSetCreatedAt() {
        Cart cart = new Cart();

        assertNull(cart.getCreatedAt());

        cart.onCreate();

        assertNotNull(cart.getCreatedAt());
        assertFalse(cart.getCreatedAt().isAfter(LocalDateTime.now()));
    }
}
