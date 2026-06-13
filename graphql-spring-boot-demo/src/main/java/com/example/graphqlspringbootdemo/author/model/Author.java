package com.example.graphqlspringbootdemo.author.model;

import com.example.graphqlspringbootdemo.common.model.CatalogItem;

import java.time.Instant;

public record Author(
        String id,
        String name,
        String bio,
        Instant createdAt,
        Instant updatedAt) implements CatalogItem {

    @Override
    public String label() {
        return name;
    }

    public String legacyName() {
        return name;
    }
}
