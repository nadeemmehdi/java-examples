package com.example.graphqlspringbootdemo.book.model;

import com.example.graphqlspringbootdemo.book.web.input.Genre;
import com.example.graphqlspringbootdemo.common.model.CatalogItem;

import java.time.Instant;

public record Book(
        String id,
        String title,
        String description,
        int pages,
        int publicationYear,
        Instant publishedAt,
        Genre genre,
        String authorId,
        Instant createdAt,
        Instant updatedAt) implements CatalogItem {

    @Override
    public String label() {
        return title;
    }

    public String legacyTitle() {
        return title;
    }
}
