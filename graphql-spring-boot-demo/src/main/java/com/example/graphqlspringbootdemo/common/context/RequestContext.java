package com.example.graphqlspringbootdemo.common.context;

public record RequestContext(String userId, String role, boolean authenticated) {

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
