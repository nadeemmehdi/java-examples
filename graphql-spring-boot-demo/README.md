# Spring Boot GraphQL Demo

This project is a small Spring Boot + Maven application that demonstrates the core and advanced GraphQL concepts in one place, using an in-memory catalog so the behavior stays easy to inspect.

## What it demonstrates

- Single GraphQL endpoint at `POST /graphql`
- Schema-first development with `.graphqls`
- Queries, mutations, and subscriptions
- Object types, input types, enums, interfaces, and unions
- Custom scalar (`DateTime`)
- Pagination, filtering, and sorting
- Fragment usage with `__typename`, named fragments, and inline fragments
- Nested field resolution for `Book.author`
- Batch loading for nested resolution
- Validation, not-found handling, and auth/authorization
- Live schema introspection through the local browser explorer

## Run it

```bash
mvn spring-boot:run
```

Open:

- GraphQL endpoint: `http://localhost:8080/graphql`
- Local explorer: `http://localhost:8080/graphiql`

## Security headers

Some operations are protected by request context headers:

- `X-User`: the caller identity
- `X-Role`: the caller role, for example `USER` or `ADMIN`

Example admin request headers:

```http
X-User: admin
X-Role: ADMIN
Content-Type: application/json
```

## Schema highlights

- `Query.books`
- `Query.bookById(id: ID!)`
- `Query.authors`
- `Query.authorById(id: ID!)`
- `Query.booksByGenre(genre: Genre!)`
- `Query.booksPage(page: Int, size: Int, filter: BookFilterInput, sort: BookSortInput)`
- `Query.catalogItems`
- `Query.search(term: String!)`
- `Query.serverTime`
- `Query.adminStats`
- `Mutation.createAuthor(input: AuthorInput!)`
- `Mutation.updateAuthor(id: ID!, input: AuthorInput!)`
- `Mutation.deleteAuthor(id: ID!)`
- `Mutation.createBook(input: BookInput!)`
- `Mutation.updateBook(id: ID!, input: BookUpdateInput!)`
- `Mutation.deleteBook(id: ID!)`
- `Subscription.bookCreated`
- `interface CatalogItem`
- `union SearchResult = Book | Author`
- `scalar DateTime`

## Example 1: nested query

```graphql
query {
  books {
    id
    title
    genre
    publicationYear
    author {
      id
      name
      bio
    }
  }
}
```

## Example 2: interface, union, and fragments

```graphql
query {
  catalogItems {
    __typename
    ...CatalogItemFields
    ... on Author {
      name
    }
    ... on Book {
      title
      publishedAt
    }
  }
}

fragment CatalogItemFields on CatalogItem {
  id
  label
}
```

The `__typename` field lets the client see the concrete type returned by the interface or union.

## Example 3: pagination, filtering, and sorting

```graphql
query {
  booksPage(
    page: 0
    size: 2
    filter: { genre: TECHNOLOGY, text: "GraphQL" }
    sort: { field: TITLE, direction: DESC }
  ) {
    page
    size
    totalElements
    totalPages
    hasNext
    hasPrevious
    items {
      title
      genre
    }
  }
}
```

## Example 4: custom scalar and mutation

```graphql
mutation {
  createBook(input: {
    title: "GraphQL with Spring Boot"
    description: "A practical demo of GraphQL features."
    pages: 240
    publicationYear: 2026
    publishedAt: "2026-06-01T00:00:00Z"
    genre: TECHNOLOGY
    authorId: "1"
  }) {
    id
    title
    publishedAt
  }
}
```

## Example 5: subscription

```graphql
subscription {
  bookCreated {
    id
    title
    genre
  }
}
```

If you run the subscription in the browser explorer, then create a book from Postman or another client, the new book is pushed to the subscription stream.

## Example 6: auth-protected query

```graphql
query {
  adminStats {
    bookCount
    authorCount
    requestedBy
  }
}
```

Use `X-User` and `X-Role: ADMIN` for this query.

## Postman examples

Use `POST http://localhost:8080/graphql` with header `Content-Type: application/json`.

Nested query:

```json
{
  "query": "query { books { id title genre publicationYear author { id name bio } } }"
}
```

Fragment query:

```json
{
  "query": "query { catalogItems { __typename ...CatalogItemFields ... on Author { name } ... on Book { title } } } fragment CatalogItemFields on CatalogItem { id label }"
}
```

Admin query:

```json
{
  "query": "query { adminStats { bookCount authorCount requestedBy } }"
}
```

Add these headers when running the admin query:

```http
X-User: admin
X-Role: ADMIN
```

## Error behavior

- Missing entities return GraphQL errors with a clear message.
- Invalid input is rejected by validation.
- Non-admin access to protected operations returns a GraphQL error.
- Enum and scalar violations are enforced by the schema before controller logic runs.

## Project structure

- `src/main/java/.../GraphqlSpringBootDemoApplication.java` - application entry point
- `src/main/java/.../book` - book model, service, controller, and repository
- `src/main/java/.../author` - author model, service, controller, and repository
- `src/main/java/.../catalog` - search, pagination, subscription, and admin examples
- `src/main/java/.../common` - shared error handling, config, and request context
- `src/main/resources/graphql/schema.graphqls` - GraphQL contract
- `src/main/resources/static/graphiql/index.html` - local browser explorer
- `src/test/java/...` - integration tests for the GraphQL features

## Tests

```bash
mvn test
```

The test suite covers:

- nested queries
- interfaces, unions, and fragments
- custom scalar parsing and serialization
- pagination/filter/sort
- subscriptions
- auth and authorization
- batch loading

## Manual testing

See [`docs/manual-testing.md`](C:/iag/IntelliJ_Workspace/java-examples/graphql-spring-boot-demo/docs/manual-testing.md) for a step-by-step checklist and [`docs/graphql-demo.postman_collection.json`](C:/iag/IntelliJ_Workspace/java-examples/graphql-spring-boot-demo/docs/graphql-demo.postman_collection.json) for an importable Postman collection.

For Postman WebSocket subscription steps, see [`docs/postman-testing.md`](C:/iag/IntelliJ_Workspace/java-examples/graphql-spring-boot-demo/docs/postman-testing.md).

For interview preparation, see [`docs/graphql-production-interview-guide.md`](C:/iag/IntelliJ_Workspace/java-examples/graphql-spring-boot-demo/docs/graphql-production-interview-guide.md).
