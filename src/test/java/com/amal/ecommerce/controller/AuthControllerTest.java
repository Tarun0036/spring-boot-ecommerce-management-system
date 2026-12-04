
package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.RegisterRequestDTO;
import com.amal.ecommerce.dto.LoginRequestDTO;
import com.amal.ecommerce.dto.LoginResponseDTO;
import com.amal.ecommerce.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        AuthController controller = new AuthController(authService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void register_ShouldReturn201_WhenRegistrationSuccessful()
            throws Exception {

        RegisterRequestDTO request = mock(RegisterRequestDTO.class);

        when(authService.register(any(RegisterRequestDTO.class)))
                .thenReturn("User registered successfully");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully"));

        verify(authService).register(any(RegisterRequestDTO.class));
    }

    @Test
    void login_ShouldReturn200_WhenLoginSuccessful()
            throws Exception {

        LoginRequestDTO request = mock(LoginRequestDTO.class);
        LoginResponseDTO response = mock(LoginResponseDTO.class);

        when(authService.login(any(LoginRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authService).login(any(LoginRequestDTO.class));
    }
}
