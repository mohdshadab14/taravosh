package com.sha.taravosh.api.consumer;

import com.sha.taravosh.api.BookDto;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Profile("consumer")
@RestController
@RequestMapping("/api/learning/web-client/books")
public class WebClientConsumerController {

    private final WebClient webClient;

    public WebClientConsumerController(WebClient providerWebClient) {
        this.webClient = providerWebClient;
    }

    @GetMapping
    public List<BookDto> all() {
        return webClient.get()
                .uri("/api/provider/books")
                .retrieve()
                .bodyToFlux(BookDto.class)
                .collectList()
                .block();
    }

    @GetMapping("/{id}")
    public BookDto byId(@PathVariable long id) {
        return webClient.get()
                .uri("/api/provider/books/{id}", id)
                .retrieve()
                .bodyToMono(BookDto.class)
                .block();
    }
}

