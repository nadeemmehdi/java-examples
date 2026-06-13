package com.example.graphqlspringbootdemo.book.web.service;

import com.example.graphqlspringbootdemo.author.web.service.AuthorService;
import com.example.graphqlspringbootdemo.book.model.Book;
import com.example.graphqlspringbootdemo.book.web.error.NotFoundException;
import com.example.graphqlspringbootdemo.book.web.input.BookFilterInput;
import com.example.graphqlspringbootdemo.book.web.input.BookInput;
import com.example.graphqlspringbootdemo.book.web.input.BookSortField;
import com.example.graphqlspringbootdemo.book.web.input.BookSortInput;
import com.example.graphqlspringbootdemo.book.web.input.BookUpdateInput;
import com.example.graphqlspringbootdemo.book.web.input.Genre;
import com.example.graphqlspringbootdemo.book.web.input.SortDirection;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class BookService {

    private final InMemoryBookRepository repository;
    private final AuthorService authorService;
    private final BookEventPublisher bookEventPublisher;

    public BookService(InMemoryBookRepository repository, AuthorService authorService, BookEventPublisher bookEventPublisher) {
        this.repository = repository;
        this.authorService = authorService;
        this.bookEventPublisher = bookEventPublisher;
    }

    public List<Book> findAll() {
        return repository.findAll();
    }

    public Book findById(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Book", id));
    }

    public List<Book> findByGenre(Genre genre) {
        return repository.findByGenre(genre);
    }

    public List<Book> search(String term) {
        if (term == null || term.isBlank()) {
            return findAll();
        }
        return repository.search(term);
    }

    public Book create(BookInput input) {
        authorService.findById(input.authorId());
        Instant now = Instant.now();
        Book book = new Book(
                repository.nextId(),
                input.title(),
                input.description(),
                input.pages(),
                input.publicationYear(),
                input.publishedAt(),
                input.genre(),
                input.authorId(),
                now,
                now);
        Book saved = repository.save(book);
        bookEventPublisher.publish(saved);
        return saved;
    }

    public Book update(String id, BookUpdateInput input) {
        Book existing = findById(id);
        String authorId = input.authorId() != null ? input.authorId() : existing.authorId();
        authorService.findById(authorId);
        Instant now = Instant.now();
        Book updated = new Book(
                existing.id(),
                input.title() != null ? input.title() : existing.title(),
                input.description() != null ? input.description() : existing.description(),
                input.pages() != null ? input.pages() : existing.pages(),
                input.publicationYear() != null ? input.publicationYear() : existing.publicationYear(),
                input.publishedAt() != null ? input.publishedAt() : existing.publishedAt(),
                input.genre() != null ? input.genre() : existing.genre(),
                authorId,
                existing.createdAt(),
                now);
        return repository.save(updated);
    }

    public boolean delete(String id) {
        findById(id);
        repository.delete(id);
        return true;
    }

    public List<Book> findPage(BookFilterInput filter, BookSortInput sort, int page, int size) {
        List<Book> books = repository.findAll().stream()
                .filter(book -> filter == null || matchesFilter(book, filter))
                .sorted(sort == null ? Comparator.comparing(Book::createdAt) : comparatorFor(sort))
                .toList();

        int start = Math.min(page * size, books.size());
        int end = Math.min(start + size, books.size());
        return books.subList(start, end);
    }

    public int countFiltered(BookFilterInput filter) {
        return (int) repository.findAll().stream()
                .filter(book -> filter == null || matchesFilter(book, filter))
                .count();
    }

    private boolean matchesFilter(Book book, BookFilterInput filter) {
        boolean genreMatches = filter.genre() == null || book.genre() == filter.genre();
        boolean authorMatches = filter.authorId() == null || filter.authorId().equals(book.authorId());
        boolean textMatches = filter.text() == null
                || containsIgnoreCase(book.title(), filter.text())
                || containsIgnoreCase(book.description(), filter.text());
        return genreMatches && authorMatches && textMatches;
    }

    private boolean containsIgnoreCase(String source, String needle) {
        return source != null && source.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }

    private Comparator<Book> comparatorFor(BookSortInput sort) {
        if (sort == null || sort.field() == null) {
            return Comparator.comparing(Book::createdAt);
        }
        Comparator<Book> comparator = switch (sort.field()) {
            case TITLE -> Comparator.comparing(Book::title, String.CASE_INSENSITIVE_ORDER);
            case PUBLICATION_YEAR -> Comparator.comparingInt(Book::publicationYear);
            case CREATED_AT -> Comparator.comparing(Book::createdAt);
        };
        return sort.direction() == SortDirection.DESC ? comparator.reversed() : comparator;
    }
}
