package com.spa.trackerformov.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tmdb.api")
@Getter
@Setter
public class TmdbProperties {
    private String key;
    private String baseUrl;
    private String imageBaseUrl;
}