package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.LoginRequestDTO;
import com.amal.ecommerce.dto.RegisterRequestDTO;
import com.amal.ecommerce.entity.User;
import com.amal.ecommerce.repository.UserRepository;
import com.amal.ecommerce.security.JWTUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.amal.ecommerce.dto.LoginResponseDTO;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest
{
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JWTUtil jwtUtil;

    @InjectMocks
    private AuthService authService;


    // 1. Successful Registration
    @Test
    void register_ShouldRegisterUser_WhenEmailIsNew() {

        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setName("Amal");
        request.setEmail("amal@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("amal@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        String response = authService.register(request);

        assertEquals("User Registered Successfully", response);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("Amal", savedUser.getName());
        assertEquals("amal@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals("USER", savedUser.getRole());

        verify(passwordEncoder).encode("password123");
    }


    // 2. Registration with Duplicate Email
    @Test
    void register_ShouldThrowException_WhenEmailAlreadyExists() {

        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setName("Amal");
        request.setEmail("amal@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("amal@gmail.com"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.register(request)
        );

        assertEquals(
                "Email is already Registered",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }


    // 3. Successful Login
    @Test
    void login_ShouldReturnToken_WhenCredentialsAreValid() {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("amal@gmail.com");
        request.setPassword("password123");

        User user = new User();
        user.setName("Amal");
        user.setEmail("amal@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole("USER");

        when(userRepository.findByEmail("amal@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtUtil.generateToken("amal@gmail.com"))
                .thenReturn("mock-jwt-token");

        LoginResponseDTO response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("Login successful", response.getMessage());

        verify(userRepository).findByEmail("amal@gmail.com");

        verify(passwordEncoder).matches(
                "password123", "encodedPassword");

        verify(jwtUtil).generateToken("amal@gmail.com");
    }


    // 4. Login with Unknown Email
    @Test
    void login_ShouldThrowException_WhenEmailDoesNotExist() {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("unknown@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtUtil);
    }


    // 5. Login with Incorrect Password
    @Test
    void login_ShouldThrowException_WhenPasswordIsIncorrect() {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("amal@gmail.com");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setEmail("amal@gmail.com");
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("amal@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword", "encodedPassword"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verify(jwtUtil, never()).generateToken(anyString());
    }

}
