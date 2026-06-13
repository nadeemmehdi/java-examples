package com.example.graphqlspringbootdemo.book.web.error;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String type, String id) {
        super(type + " with id '" + id + "' was not found");
    }
}
