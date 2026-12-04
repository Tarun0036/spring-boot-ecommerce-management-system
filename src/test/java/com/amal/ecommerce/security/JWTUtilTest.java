
package com.amal.ecommerce.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JWTUtilTest {

    private JWTUtil jwtUtil;

    private final String secret =
            "my-super-secret-key-for-jwt-testing-123456";

    @BeforeEach
    void setUp() {
        jwtUtil = new JWTUtil();

        ReflectionTestUtils.setField(
                jwtUtil,
                "secretKey",
                secret
        );
    }

    @Test
    void generateToken_ShouldGenerateValidToken() {

        String email = "user@example.com";

        String token = jwtUtil.generateToken(email);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(email, jwtUtil.extractEmail(token));
    }

    @Test
    void extractEmail_ShouldReturnEmail_WhenTokenIsValid() {

        String token = jwtUtil.generateToken("user@example.com");

        String extractedEmail = jwtUtil.extractEmail(token);

        assertEquals("user@example.com", extractedEmail);
    }

    @Test
    void validateToken_ShouldReturnTrue_WhenTokenIsValid() {

        String token = jwtUtil.generateToken("user@example.com");

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenTokenIsInvalid() {

        String invalidToken = "invalid.token.value";

        assertFalse(jwtUtil.validateToken(invalidToken));
    }

    @Test
    void extractEmail_ShouldThrowException_WhenTokenIsInvalid() {

        String invalidToken = "invalid.token.value";

        assertThrows(
                Exception.class,
                () -> jwtUtil.extractEmail(invalidToken)
        );
    }
}
