package com.sha.taravosh.api.consumer;

import com.sha.taravosh.api.BookDto;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Profile("consumer")
@RestController
@RequestMapping("/api/learning/rest-client/books")
public class RestClientConsumerController {

    private final RestClient restClient;

    public RestClientConsumerController(RestClient providerRestClient) {
        this.restClient = providerRestClient;
    }

    @GetMapping
    public List<BookDto> all() {
        BookDto[] books = restClient.get()
                .uri("/api/provider/books")
                .retrieve()
                .body(BookDto[].class);
        return Arrays.asList(books == null ? new BookDto[0] : books);
    }

    @GetMapping("/{id}")
    public BookDto byId(@PathVariable long id) {
        return restClient.get()
                .uri("/api/provider/books/{id}", id)
                .retrieve()
                .body(BookDto.class);
    }
}

