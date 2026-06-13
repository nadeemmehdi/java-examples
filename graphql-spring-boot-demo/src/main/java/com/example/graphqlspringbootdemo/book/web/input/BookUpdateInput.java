package com.example.graphqlspringbootdemo.book.web.input;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record BookUpdateInput(
        @Size(max = 200, message = "Book title must be 200 characters or fewer")
        String title,
        @Size(max = 1000, message = "Description must be 1000 characters or fewer")
        String description,
        @Min(value = 1, message = "Page count must be at least 1")
        Integer pages,
        @Min(value = 1000, message = "Publication year must be realistic")
        Integer publicationYear,
        Instant publishedAt,
        Genre genre,
        String authorId) {
}
