package com.alzhecare.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
        JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
        throws Exception {

        return http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> {})
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");

                    response.getWriter().write(
                        "{\"message\":\"No se requiere una autenticación válida para acceder a este recurso.\"}"
                    );
                })
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/articles",
                        "/api/articles/**",
                        "/api/categories",
                        "/api/categories/**",
                        "/api/article-categories",
                        "/api/article-categories/**")
                .permitAll()

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/articles/**",
                        "/api/categories/**",
                        "/api/article-categories/**")
                .hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/articles/**",
                        "/api/categories/**",
                        "/api/article-categories/**")
                .hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/articles/**",
                        "/api/categories/**",
                        "/api/article-categories/**")
                .hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/articles/**",
                        "/api/categories/**",
                        "/api/article-categories/**")
                .hasRole("ADMIN")
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/reports/**")
                .hasRole("ADMIN")

                .anyRequest()
                .authenticated()
            )
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )
            .build();
    }
}