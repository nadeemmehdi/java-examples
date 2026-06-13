package com.example.graphqlspringbootdemo.book.web.model;

import com.example.graphqlspringbootdemo.book.model.Book;

import java.util.List;

public record BookPage(
        List<Book> items,
        int page,
        int size,
        int totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious) {
}
