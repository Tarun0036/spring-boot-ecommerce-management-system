
package com.amal.ecommerce.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseDTOTest {

    @Test
    void noArgsConstructor_shouldInitializeFieldsToNull() {
        LoginResponseDTO response = new LoginResponseDTO();

        assertNull(response.getToken());
        assertNull(response.getMessage());
    }

    @Test
    void allArgsConstructor_shouldInitializeFields() {
        LoginResponseDTO response =
                new LoginResponseDTO("jwt-token-123", "Login successful");

        assertEquals("jwt-token-123", response.getToken());
        assertEquals("Login successful", response.getMessage());
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        LoginResponseDTO response = new LoginResponseDTO();

        response.setToken("updated-token");
        response.setMessage("Welcome back");

        assertEquals("updated-token", response.getToken());
        assertEquals("Welcome back", response.getMessage());
    }
}
