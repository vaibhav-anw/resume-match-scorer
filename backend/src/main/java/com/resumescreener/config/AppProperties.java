package com.resumescreener.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Gemini gemini, Resume resume, Cors cors) {

    public record Gemini(String apiKey, String baseUrl, String model) {
    }

    public record Resume(int maxCharacters) {
    }

    public record Cors(List<String> allowedOrigins) {
    }
}
