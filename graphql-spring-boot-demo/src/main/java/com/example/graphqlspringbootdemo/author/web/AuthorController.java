package com.example.graphqlspringbootdemo.author.web;

import com.example.graphqlspringbootdemo.author.model.Author;
import com.example.graphqlspringbootdemo.author.web.input.AuthorInput;
import com.example.graphqlspringbootdemo.author.web.service.AuthorService;
import com.example.graphqlspringbootdemo.common.context.RequestContext;
import com.example.graphqlspringbootdemo.common.error.ForbiddenException;
import com.example.graphqlspringbootdemo.common.error.UnauthorizedException;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @QueryMapping
    public List<Author> authors() {
        return authorService.findAll();
    }

    @QueryMapping
    public Author authorById(@Argument String id) {
        return authorService.findById(id);
    }

    @MutationMapping
    public Author createAuthor(@Argument @Valid AuthorInput input) {
        return authorService.create(input);
    }

    @MutationMapping
    public Author updateAuthor(@Argument String id, @Argument @Valid AuthorInput input) {
        return authorService.update(id, input);
    }

    @MutationMapping
    public boolean deleteAuthor(@Argument String id,
                                @ContextValue(name = "requestContext") RequestContext requestContext) {
        requireAdmin(requestContext);
        return authorService.delete(id);
    }

    private void requireAdmin(RequestContext requestContext) {
        if (requestContext == null || !requestContext.authenticated()) {
            throw new UnauthorizedException("Authentication is required");
        }
        if (!requestContext.isAdmin()) {
            throw new ForbiddenException("Admin role is required");
        }
    }
}
