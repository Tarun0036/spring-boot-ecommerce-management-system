
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void defaultConstructor_ShouldCreateUser() {
        User user = new User();

        assertNotNull(user);
        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertNull(user.getRole());
        assertNull(user.getCreatedAt());
    }

    @Test
    void gettersAndSetters_ShouldWorkCorrectly() {
        User user = new User();

        LocalDateTime createdAt = LocalDateTime.now();

        user.setId(1L);
        user.setName("Amal Tarun");
        user.setEmail("amal@example.com");
        user.setPassword("encodedPassword");
        user.setRole("USER");
        user.setCreatedAt(createdAt);

        assertEquals(1L, user.getId());
        assertEquals("Amal Tarun", user.getName());
        assertEquals("amal@example.com", user.getEmail());
        assertEquals("encodedPassword", user.getPassword());
        assertEquals("USER", user.getRole());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void onCreate_ShouldSetCreatedAt() {
        User user = new User();

        assertNull(user.getCreatedAt());

        user.onCreate();

        assertNotNull(user.getCreatedAt());
        assertFalse(user.getCreatedAt().isAfter(LocalDateTime.now()));
    }
}
