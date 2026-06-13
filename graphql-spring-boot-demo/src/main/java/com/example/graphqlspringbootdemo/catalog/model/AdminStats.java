package com.example.graphqlspringbootdemo.catalog.model;

public record AdminStats(int bookCount, int authorCount, String requestedBy) {
}
