package com.sha.taravosh.api.provider;

import com.sha.taravosh.api.BookDto;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Profile("provider")
@RestController
@RequestMapping("/api/provider/books")
public class ProviderController {

    private final List<BookDto> books = List.of(
            new BookDto(1, "Clean Code", "Robert C. Martin"),
            new BookDto(2, "Effective Java", "Joshua Bloch"),
            new BookDto(3, "Spring in Action", "Craig Walls")
    );

    @GetMapping
    public List<BookDto> all() {
        return books;
    }

    @GetMapping("/{id}")
    public BookDto byId(@PathVariable long id) {
        return books.stream()
                .filter(book -> book.id() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book " + id + " not found"));
    }
}

