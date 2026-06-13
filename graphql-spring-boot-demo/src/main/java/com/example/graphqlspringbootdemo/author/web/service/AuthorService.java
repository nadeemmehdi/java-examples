package com.example.graphqlspringbootdemo.author.web.service;

import com.example.graphqlspringbootdemo.author.model.Author;
import com.example.graphqlspringbootdemo.author.web.input.AuthorInput;
import com.example.graphqlspringbootdemo.book.web.error.NotFoundException;
import com.example.graphqlspringbootdemo.book.web.service.InMemoryBookRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuthorService {

    private final InMemoryAuthorRepository repository;
    private final InMemoryBookRepository bookRepository;

    public AuthorService(InMemoryAuthorRepository repository, InMemoryBookRepository bookRepository) {
        this.repository = repository;
        this.bookRepository = bookRepository;
    }

    public List<Author> findAll() {
        return repository.findAll();
    }

    public Author findById(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Author", id));
    }

    public Author create(AuthorInput input) {
        Instant now = Instant.now();
        return repository.save(new Author(repository.nextId(), input.name(), input.bio(), now, now));
    }

    public Author update(String id, AuthorInput input) {
        Author existing = findById(id);
        Instant now = Instant.now();
        Author updated = new Author(existing.id(), input.name(), input.bio(), existing.createdAt(), now);
        return repository.save(updated);
    }

    public boolean delete(String id) {
        findById(id);
        if (bookRepository.existsByAuthorId(id)) {
            throw new IllegalStateException("Cannot delete an author that still has books");
        }
        repository.delete(id);
        return true;
    }

    public List<Author> findByIds(Iterable<String> ids) {
        return repository.findAllByIds(ids);
    }

    public List<Author> search(String term) {
        return repository.findMatching(term);
    }

    public int getBatchLoadCount() {
        return repository.getBatchLoadCount();
    }

    public void resetBatchLoadCount() {
        repository.resetBatchLoadCount();
    }
}
