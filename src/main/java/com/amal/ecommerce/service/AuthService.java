package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.RegisterRequestDTO;
import com.amal.ecommerce.entity.User;
import com.amal.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.amal.ecommerce.dto.LoginRequestDTO;
import com.amal.ecommerce.dto.LoginResponseDTO;
import com.amal.ecommerce.security.JWTUtil;

@Service
public class AuthService
{
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JWTUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JWTUtil jwtUtil)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String register(RegisterRequestDTO request)
    {
       if(userRepository.existsByEmail(request.getEmail()))
        {
            throw  new RuntimeException("Email is already Registered");
        }

        User user = new User();
       user.setName(request.getName());
       user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
       user.setRole("USER");

       userRepository.save(user);

       return "User Registered Successfully";
    }

    public LoginResponseDTO login(LoginRequestDTO request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new LoginResponseDTO(token, "Login successful");
    }
}
