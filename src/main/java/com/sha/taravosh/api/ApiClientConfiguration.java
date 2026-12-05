package com.sha.taravosh.api;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(ApiProperties.class)
public class ApiClientConfiguration {

    @Bean
    RestClient providerRestClient(ApiProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.providerBaseUrl())
                .build();
    }

    @Bean
    WebClient providerWebClient(ApiProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.providerBaseUrl())
                .build();
    }

    @Bean
    WebClient externalWebClient(ApiProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.externalBaseUrl())
                .build();
    }
}

