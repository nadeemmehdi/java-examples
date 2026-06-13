package com.example.graphqlspringbootdemo.author.web.service;

import com.example.graphqlspringbootdemo.author.model.Author;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class InMemoryAuthorRepository {

    private final Map<String, Author> authors = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);
    private final AtomicInteger batchLoadCount = new AtomicInteger();

    @PostConstruct
    void seed() {
        Instant base = Instant.parse("2026-01-01T10:00:00Z");
        save(new Author(nextId(), "Ava Stone", "Backend engineer and technical writer.", base, base));
        save(new Author(nextId(), "Noah Kim", "Writes practical Java and API guides.", base.plusSeconds(3600), base.plusSeconds(3600)));
    }

    public List<Author> findAll() {
        return new ArrayList<>(authors.values());
    }

    public Optional<Author> findById(String id) {
        return Optional.ofNullable(authors.get(id));
    }

    public Author save(Author author) {
        authors.put(author.id(), author);
        return author;
    }

    public List<Author> findAllByIds(Iterable<String> ids) {
        batchLoadCount.incrementAndGet();
        List<Author> results = new ArrayList<>();
        for (String id : ids) {
            results.add(authors.get(id));
        }
        return results;
    }

    public List<Author> findMatching(String term) {
        String normalized = term.toLowerCase();
        return authors.values().stream()
                .filter(author -> author.name().toLowerCase().contains(normalized)
                        || (author.bio() != null && author.bio().toLowerCase().contains(normalized)))
                .toList();
    }

    public void delete(String id) {
        authors.remove(id);
    }

    public String nextId() {
        return String.valueOf(sequence.getAndIncrement());
    }

    public int getBatchLoadCount() {
        return batchLoadCount.get();
    }

    public void resetBatchLoadCount() {
        batchLoadCount.set(0);
    }
}
