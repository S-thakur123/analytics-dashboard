package com.developersarena.analytics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ProjectConfig {

    @Bean
    public WebClient mlClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8000") // This points to your FastAPI service
                .build();
    }
}