package com.example.graphqlspringbootdemo.catalog.service;

import com.example.graphqlspringbootdemo.author.model.Author;
import com.example.graphqlspringbootdemo.author.web.service.AuthorService;
import com.example.graphqlspringbootdemo.book.model.Book;
import com.example.graphqlspringbootdemo.book.web.input.BookFilterInput;
import com.example.graphqlspringbootdemo.book.web.input.BookSortInput;
import com.example.graphqlspringbootdemo.book.web.model.BookPage;
import com.example.graphqlspringbootdemo.book.web.service.BookService;
import com.example.graphqlspringbootdemo.catalog.model.AdminStats;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CatalogQueryService {

    private final BookService bookService;
    private final AuthorService authorService;

    public CatalogQueryService(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }

    public Instant serverTime() {
        return Instant.now();
    }

    public List<Object> catalogItems() {
        List<Object> items = new ArrayList<>();
        items.addAll(bookService.findAll());
        items.addAll(authorService.findAll());
        items.sort(Comparator.comparing(item -> {
            if (item instanceof Book book) {
                return book.createdAt();
            }
            return ((Author) item).createdAt();
        }));
        return items;
    }

    public List<Object> search(String term) {
        List<Object> results = new ArrayList<>();
        results.addAll(bookService.search(term));
        results.addAll(authorService.search(term));
        return results;
    }

    public BookPage booksPage(int page, int size, BookFilterInput filter, BookSortInput sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        int totalElements = bookService.countFiltered(filter);
        List<Book> items = bookService.findPage(filter, sort, safePage, safeSize);
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / safeSize);
        return new BookPage(
                items,
                safePage,
                safeSize,
                totalElements,
                totalPages,
                safePage < totalPages - 1,
                safePage > 0);
    }

    public AdminStats adminStats(String requestedBy) {
        return new AdminStats(bookService.findAll().size(), authorService.findAll().size(), requestedBy);
    }
}
