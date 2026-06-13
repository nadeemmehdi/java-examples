package com.example.graphqlspringbootdemo.book.web.input;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record BookInput(
        @NotBlank(message = "Book title is required")
        @Size(max = 200, message = "Book title must be 200 characters or fewer")
        String title,
        @Size(max = 1000, message = "Description must be 1000 characters or fewer")
        String description,
        @Min(value = 1, message = "Page count must be at least 1")
        int pages,
        @Min(value = 1000, message = "Publication year must be realistic")
        int publicationYear,
        @NotNull(message = "Published date is required")
        Instant publishedAt,
        @NotNull(message = "Genre is required")
        Genre genre,
        @NotBlank(message = "Author id is required")
        String authorId) {
}
