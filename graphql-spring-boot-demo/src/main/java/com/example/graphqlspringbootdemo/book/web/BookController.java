package com.example.graphqlspringbootdemo.book.web;

import com.example.graphqlspringbootdemo.author.model.Author;
import com.example.graphqlspringbootdemo.book.model.Book;
import com.example.graphqlspringbootdemo.book.web.input.BookInput;
import com.example.graphqlspringbootdemo.book.web.input.BookUpdateInput;
import com.example.graphqlspringbootdemo.book.web.input.Genre;
import com.example.graphqlspringbootdemo.book.web.service.BookService;
import com.example.graphqlspringbootdemo.author.web.service.AuthorService;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;

    public BookController(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }

    @QueryMapping
    public List<Book> books() {
        return bookService.findAll();
    }

    @QueryMapping
    public Book bookById(@Argument String id) {
        return bookService.findById(id);
    }

    @QueryMapping
    public List<Book> booksByGenre(@Argument Genre genre) {
        return bookService.findByGenre(genre);
    }

    @MutationMapping
    public Book createBook(@Argument @Valid BookInput input) {
        return bookService.create(input);
    }

    @MutationMapping
    public Book updateBook(@Argument String id, @Argument @Valid BookUpdateInput input) {
        return bookService.update(id, input);
    }

    @MutationMapping
    public boolean deleteBook(@Argument String id) {
        return bookService.delete(id);
    }

    @BatchMapping
    public Map<Book, Author> author(List<Book> books) {
        Map<String, Author> authorsById = authorService.findByIds(
                        books.stream().map(Book::authorId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Author::id, author -> author));

        return books.stream()
                .collect(Collectors.toMap(
                        book -> book,
                        book -> authorsById.get(book.authorId()),
                        (left, right) -> left,
                        LinkedHashMap::new));
    }
}
