package com.spa.trackerformov.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient tmdbWebClient(TmdbProperties props) {
        return WebClient.builder()
                .baseUrl(props.getBaseUrl())
                //Токен через хедер починился
                .defaultHeader("Authorization", "Bearer " + props.getKey())
                .defaultHeader("Accept", "application/json")
                .build();
    }
}