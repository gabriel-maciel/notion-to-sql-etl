package com.gm.notionsqletl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient notionWebClient(
            @Value("${notion.api.url}") String baseUrl,
            @Value("${notion.api.key}") String apiKey,
            @Value("${notion.api.version}") String apiVersion
    ) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Notion-Version", apiVersion)
                .build();
    }
}
