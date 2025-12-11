package com.gm.notionsqletl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Objects;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient notionWebClient(
            @Value("${notion.api.url}") String baseUrl,
            @Value("${notion.api.key}") String apiKey,
            @Value("${notion.api.version}") String apiVersion
    ) {
        return WebClient.builder()
                .baseUrl(Objects.requireNonNull(baseUrl, "notion.api.url must not be null"))
                .defaultHeader("Authorization", "Bearer " + Objects.requireNonNull(apiKey, "notion.api.key must not be null"))
                .defaultHeader("Notion-Version", Objects.requireNonNull(apiVersion, "notion.api.version must not be null"))
                .build();
    }
}
