package com.example.graphqlspringbootdemo.author.web.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorInput(
        @NotBlank(message = "Author name is required")
        @Size(max = 120, message = "Author name must be 120 characters or fewer")
        String name,
        @Size(max = 500, message = "Author bio must be 500 characters or fewer")
        String bio) {
}
