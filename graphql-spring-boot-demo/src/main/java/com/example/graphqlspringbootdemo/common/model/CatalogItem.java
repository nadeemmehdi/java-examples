package com.example.graphqlspringbootdemo.common.model;

import java.time.Instant;

public interface CatalogItem {

    String id();

    String label();

    Instant createdAt();
}
