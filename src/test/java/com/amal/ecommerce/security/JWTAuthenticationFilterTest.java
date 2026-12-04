
package com.amal.ecommerce.security;

import com.amal.ecommerce.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JWTAuthenticationFilterTest {

    private JWTUtil jwtUtil;
    private CustomUserDetailsService customUserDetailsService;
    private JWTAuthenticationFilter filter;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        jwtUtil = mock(JWTUtil.class);
        customUserDetailsService = mock(CustomUserDetailsService.class);

        filter = new JWTAuthenticationFilter(
                jwtUtil,
                customUserDetailsService
        );

        filterChain = mock(FilterChain.class);

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_ShouldContinue_WhenAuthorizationHeaderIsMissing()
            throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, customUserDetailsService);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void doFilterInternal_ShouldContinue_WhenAuthorizationHeaderIsNotBearer()
            throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic some-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, customUserDetailsService);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void doFilterInternal_ShouldNotAuthenticate_WhenTokenIsInvalid()
            throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtUtil.validateToken("invalid-token"))
                .thenReturn(false);

        filter.doFilter(request, response, filterChain);

        verify(jwtUtil).validateToken("invalid-token");
        verify(jwtUtil, never()).extractEmail(anyString());
        verifyNoInteractions(customUserDetailsService);

        verify(filterChain).doFilter(request, response);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void doFilterInternal_ShouldAuthenticate_WhenTokenIsValid()
            throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        UserDetails userDetails = User.withUsername("user@example.com")
                .password("password")
                .authorities("ROLE_USER")
                .build();

        when(jwtUtil.validateToken("valid-token"))
                .thenReturn(true);

        when(jwtUtil.extractEmail("valid-token"))
                .thenReturn("user@example.com");

        when(customUserDetailsService.loadUserByUsername(
                "user@example.com"
        )).thenReturn(userDetails);

        filter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("user@example.com",
                authentication.getName());
        assertTrue(authentication.isAuthenticated());
        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));

        verify(jwtUtil).validateToken("valid-token");
        verify(jwtUtil).extractEmail("valid-token");
        verify(customUserDetailsService)
                .loadUserByUsername("user@example.com");

        verify(filterChain).doFilter(request, response);
    }
}
