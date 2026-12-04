package com.amal.ecommerce.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.amal.ecommerce.security.JWTAuthenticationFilter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.amal.ecommerce.security.JWTUtil;
import com.amal.ecommerce.service.CustomUserDetailsService;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig
{
    private final JWTUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    public SecurityConfig(JWTUtil jwtUtil, CustomUserDetailsService customUserDetailsService)
    {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = customUserDetailsService;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "Unauthorized"
                                )
                        )
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        // Registration and login are public
                        .requestMatchers("/api/auth/**").permitAll()

                        .requestMatchers("/error").permitAll()

                        // Product read operations - USER and ADMIN
                        .requestMatchers(org.springframework.http.HttpMethod.GET,
                                "/api/products/**").hasAnyRole("USER", "ADMIN")

                        // Product write operations - ADMIN only
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/products/**").hasRole("ADMIN")

                        .requestMatchers(org.springframework.http.HttpMethod.PUT,
                                "/api/products/**").hasRole("ADMIN")

                        .requestMatchers(org.springframework.http.HttpMethod.DELETE,
                                "/api/products/**").hasRole("ADMIN")

                        // Category read operations - USER and ADMIN
                        .requestMatchers(org.springframework.http.HttpMethod.GET,
                                "/api/categories/**").hasAnyRole("USER", "ADMIN")

                        // Category write operations - ADMIN only
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/categories/**").hasRole("ADMIN")

                        .requestMatchers(org.springframework.http.HttpMethod.PUT,
                                "/api/categories/**").hasRole("ADMIN")

                        .requestMatchers(org.springframework.http.HttpMethod.DELETE,
                                "/api/categories/**").hasRole("ADMIN")

                        .requestMatchers("/api/cart/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/orders/*/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/orders/all").hasRole("ADMIN")
                        .requestMatchers("/api/orders/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/payments/**").hasAnyRole("USER", "ADMIN")

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        new JWTAuthenticationFilter(jwtUtil, userDetailsService),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

}
