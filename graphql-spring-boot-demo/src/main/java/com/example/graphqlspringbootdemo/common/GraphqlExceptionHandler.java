package com.example.graphqlspringbootdemo.common;

import com.example.graphqlspringbootdemo.book.web.error.NotFoundException;
import com.example.graphqlspringbootdemo.common.error.ForbiddenException;
import com.example.graphqlspringbootdemo.common.error.UnauthorizedException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.List;

@ControllerAdvice
public class GraphqlExceptionHandler {

    @GraphQlExceptionHandler(NotFoundException.class)
    public GraphQLError handleNotFound(NotFoundException ex) {
        return GraphqlErrorBuilder.newError()
                .message(ex.getMessage())
                .errorType(ErrorType.NOT_FOUND)
                .build();
    }

    @GraphQlExceptionHandler(BindException.class)
    public GraphQLError handleValidation(BindException ex) {
        List<String> messages = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .toList();
        return GraphqlErrorBuilder.newError()
                .message(String.join("; ", messages))
                .errorType(ErrorType.BAD_REQUEST)
                .build();
    }

    @GraphQlExceptionHandler(IllegalStateException.class)
    public GraphQLError handleIllegalState(IllegalStateException ex) {
        return GraphqlErrorBuilder.newError()
                .message(ex.getMessage())
                .errorType(ErrorType.BAD_REQUEST)
                .build();
    }

    @GraphQlExceptionHandler(UnauthorizedException.class)
    public GraphQLError handleUnauthorized(UnauthorizedException ex) {
        return GraphqlErrorBuilder.newError()
                .message(ex.getMessage())
                .errorType(ErrorType.UNAUTHORIZED)
                .build();
    }

    @GraphQlExceptionHandler(ForbiddenException.class)
    public GraphQLError handleForbidden(ForbiddenException ex) {
        return GraphqlErrorBuilder.newError()
                .message(ex.getMessage())
                .errorType(ErrorType.FORBIDDEN)
                .build();
    }

    private String formatFieldError(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }
}
