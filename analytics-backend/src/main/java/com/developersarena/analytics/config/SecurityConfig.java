package com.developersarena.analytics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                // 1. Disable CSRF for stateless APIs (common with JWT)
                .csrf(csrf -> csrf.disable())

                // 2. Define which routes are protected
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/api/auth/**").permitAll() // Allow Login/Register
                        .anyExchange().authenticated()           // Lock everything else (Streams & Search)
                )

                // 3. Disable HTTP Basic and Form Login
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())

                .build();
    }
    @Bean
    public WebClient mlClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8000")
                .build();
    }
}