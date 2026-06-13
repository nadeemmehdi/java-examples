package com.example.graphqlspringbootdemo.book.web.input;

public record BookFilterInput(Genre genre, String authorId, String text) {
}
