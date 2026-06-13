package com.example.graphqlspringbootdemo.book.web.service;

import com.example.graphqlspringbootdemo.book.model.Book;
import com.example.graphqlspringbootdemo.book.web.input.Genre;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository {

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @PostConstruct
    void seed() {
        Instant first = Instant.parse("2026-02-01T09:00:00Z");
        Instant second = Instant.parse("2026-03-01T09:00:00Z");
        save(new Book(
                nextId(),
                "Spring GraphQL in Action",
                "A demo book showing GraphQL features with Spring Boot.",
                280,
                2024,
                first,
                Genre.TECHNOLOGY,
                "1",
                first,
                first));
        save(new Book(
                nextId(),
                "GraphQL Patterns",
                "Practical patterns for flexible APIs.",
                220,
                2023,
                second,
                Genre.TECHNOLOGY,
                "2",
                second,
                second));
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public Optional<Book> findById(String id) {
        return Optional.ofNullable(books.get(id));
    }

    public List<Book> findByGenre(Genre genre) {
        return books.values().stream()
                .filter(book -> book.genre() == genre)
                .toList();
    }

    public List<Book> search(String term) {
        String normalized = term.toLowerCase();
        return books.values().stream()
                .filter(book -> book.title().toLowerCase().contains(normalized)
                        || (book.description() != null && book.description().toLowerCase().contains(normalized)))
                .toList();
    }

    public boolean existsByAuthorId(String authorId) {
        return books.values().stream().anyMatch(book -> book.authorId().equals(authorId));
    }

    public Book save(Book book) {
        books.put(book.id(), book);
        return book;
    }

    public void delete(String id) {
        books.remove(id);
    }

    public String nextId() {
        return String.valueOf(sequence.getAndIncrement());
    }
}
