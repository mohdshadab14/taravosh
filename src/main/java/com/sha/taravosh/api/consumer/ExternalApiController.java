package com.sha.taravosh.api.consumer;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Profile("consumer")
@RestController
@RequestMapping("/api/learning/external")
public class ExternalApiController {

    private final WebClient externalWebClient;

    public ExternalApiController(WebClient externalWebClient) {
        this.externalWebClient = externalWebClient;
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> user(@PathVariable int id) {
        Map<?, ?> response = externalWebClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        return (Map<String, Object>) response;
    }
}

