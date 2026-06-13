package com.example.graphqlspringbootdemo.catalog.web;

import com.example.graphqlspringbootdemo.book.model.Book;
import com.example.graphqlspringbootdemo.book.web.input.BookFilterInput;
import com.example.graphqlspringbootdemo.book.web.input.BookSortInput;
import com.example.graphqlspringbootdemo.book.web.model.BookPage;
import com.example.graphqlspringbootdemo.catalog.model.AdminStats;
import com.example.graphqlspringbootdemo.catalog.service.CatalogQueryService;
import com.example.graphqlspringbootdemo.common.context.RequestContext;
import com.example.graphqlspringbootdemo.common.error.ForbiddenException;
import com.example.graphqlspringbootdemo.common.error.UnauthorizedException;
import com.example.graphqlspringbootdemo.book.web.service.BookEventPublisher;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.List;

@Controller
public class CatalogController {

    private final CatalogQueryService catalogQueryService;
    private final BookEventPublisher bookEventPublisher;

    public CatalogController(CatalogQueryService catalogQueryService,
                             BookEventPublisher bookEventPublisher) {
        this.catalogQueryService = catalogQueryService;
        this.bookEventPublisher = bookEventPublisher;
    }

    @QueryMapping
    public Instant serverTime() {
        return catalogQueryService.serverTime();
    }

    @QueryMapping
    public List<Object> catalogItems() {
        return catalogQueryService.catalogItems();
    }

    @QueryMapping
    public List<Object> search(@Argument String term) {
        return catalogQueryService.search(term);
    }

    @QueryMapping
    public BookPage booksPage(@Argument Integer page,
                              @Argument Integer size,
                              @Argument BookFilterInput filter,
                              @Argument BookSortInput sort) {
        int pageNumber = page != null ? page : 0;
        int pageSize = size != null ? size : 5;
        return catalogQueryService.booksPage(pageNumber, pageSize, filter, sort);
    }

    @QueryMapping
    public AdminStats adminStats(@ContextValue(name = "requestContext") RequestContext requestContext) {
        requireAuthenticated(requestContext);
        requireAdmin(requestContext);
        return catalogQueryService.adminStats(requestContext.userId());
    }

    @SubscriptionMapping
    public Flux<Book> bookCreated() {
        return bookEventPublisher.stream();
    }

    private void requireAuthenticated(RequestContext requestContext) {
        if (requestContext == null || !requestContext.authenticated()) {
            throw new UnauthorizedException("Authentication is required");
        }
    }

    private void requireAdmin(RequestContext requestContext) {
        if (!requestContext.isAdmin()) {
            throw new ForbiddenException("Admin role is required");
        }
    }
}
