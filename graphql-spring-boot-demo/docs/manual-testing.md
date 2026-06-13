# Manual Testing Guide

Use this checklist to validate the GraphQL demo by hand.

## Prerequisites

1. Open a terminal in `C:\iag\IntelliJ_Workspace\java-examples\graphql-spring-boot-demo`
2. Start the app:

```powershell
mvn spring-boot:run
```

3. Confirm these URLs are reachable:
- `http://localhost:8080/graphql`
- `http://localhost:8080/graphiql`

## 1. Schema and explorer

Open `http://localhost:8080/graphiql`.

Verify:
- the schema loads
- the example buttons work
- deprecated fields appear in the schema summary
- `Query`, `Mutation`, `Subscription`, `Book`, `Author`, `CatalogItem`, and `SearchResult` are visible

## 2. Basic nested query

Send this request to `POST http://localhost:8080/graphql`:

```json
{
  "query": "query { books { id title genre publicationYear author { id name bio } } }"
}
```

Verify:
- the response contains `data.books`
- each book includes a nested `author`

## 3. Interface, union, and fragments

Send this request:

```json
{
  "query": "query { catalogItems { __typename ...CatalogItemFields ... on Author { name } ... on Book { title publishedAt } } } fragment CatalogItemFields on CatalogItem { id label }"
}
```

Verify:
- `__typename` is present
- both `Author` and `Book` results can appear
- fragment fields resolve correctly
- inline fragments return type-specific fields

## 4. Search query

Send this request:

```json
{
  "query": "query { search(term: \"GraphQL\") { __typename ... on Book { title } ... on Author { name } } }"
}
```

Verify:
- the query returns a mixed result set
- fragments are required to read type-specific fields

## 5. Custom scalar

Send this request:

```json
{
  "query": "mutation { createBook(input: { title: \"GraphQL Scalars\", description: \"Scalar test\", pages: 120, publicationYear: 2026, publishedAt: \"2026-06-01T00:00:00Z\", genre: TECHNOLOGY, authorId: \"1\" }) { id title publishedAt } }"
}
```

Verify:
- `publishedAt` is accepted as an ISO-8601 value
- the response returns the value serialized as a string

Try an invalid value:

```json
{
  "query": "mutation { createBook(input: { title: \"Bad Scalar\", description: \"Invalid date\", pages: 120, publicationYear: 2026, publishedAt: \"not-a-date\", genre: TECHNOLOGY, authorId: \"1\" }) { id } }"
}
```

Verify:
- the request fails with a GraphQL error

## 6. Pagination, filtering, and sorting

Send this request:

```json
{
  "query": "query { booksPage(page: 0, size: 1, filter: { genre: TECHNOLOGY }, sort: { field: TITLE, direction: DESC }) { page size totalElements totalPages hasNext hasPrevious items { title genre } } }"
}
```

Verify:
- `page` and `size` are returned
- `totalElements` and `totalPages` are populated
- `items` contains the filtered records
- the result order follows the sort input

## 7. CRUD mutations

Create author:

```json
{
  "query": "mutation { createAuthor(input: { name: \"Maya Patel\", bio: \"Writes about distributed systems.\" }) { id name bio } }"
}
```

Create book:

```json
{
  "query": "mutation { createBook(input: { title: \"Manual Test Book\", description: \"Created by hand.\", pages: 200, publicationYear: 2026, publishedAt: \"2026-06-02T00:00:00Z\", genre: TECHNOLOGY, authorId: \"1\" }) { id title author { name } } }"
}
```

Update author:

```json
{
  "query": "mutation { updateAuthor(id: \"1\", input: { name: \"Ava Stone Updated\", bio: \"Updated bio.\" }) { id name bio } }"
}
```

Delete book:

```json
{
  "query": "mutation { deleteBook(id: \"1\") }"
}
```

Verify:
- create returns the new object
- update returns the changed fields
- delete returns `true`

## 8. Auth and authorization

For protected requests, add these headers:

```http
X-User: admin
X-Role: ADMIN
Content-Type: application/json
```

Admin stats query:

```json
{
  "query": "query { adminStats { bookCount authorCount requestedBy } }"
}
```

Verify:
- without headers, the request fails with an authentication error
- with `X-Role: USER`, admin-only operations fail with a forbidden error
- with `X-Role: ADMIN`, the query succeeds

Admin-only deletion:

```json
{
  "query": "mutation { deleteAuthor(id: \"2\") }"
}
```

## 9. Deprecated fields

Send this request:

```json
{
  "query": "query { books { id legacyTitle } authors { id legacyName } }"
}
```

Verify:
- the fields still resolve
- the schema marks them as deprecated in the explorer

## 10. Subscription

Subscriptions require a WebSocket-capable GraphQL client such as Insomnia or Altair.

Use:
- WebSocket endpoint: `ws://localhost:8080/graphql`

Subscription:

```graphql
subscription {
  bookCreated {
    id
    title
    genre
  }
}
```

Then create a book in another client:

```json
{
  "query": "mutation { createBook(input: { title: \"Subscription Book\", description: \"Triggers a subscription.\", pages: 210, publicationYear: 2026, publishedAt: \"2026-06-03T00:00:00Z\", genre: TECHNOLOGY, authorId: \"1\" }) { id title } }"
}
```

Verify:
- the subscription client receives the new book event in real time

## 11. Batch loading

Send:

```json
{
  "query": "query { books { id title author { id name } } }"
}
```

Verify:
- nested authors resolve correctly
- the batch-loading behavior is covered by the automated test suite

## 12. End-to-end sanity check

If all of the following pass, the demo is working correctly:
- schema introspection in the browser
- nested queries
- fragments
- custom scalar parsing
- paging/filtering/sorting
- CRUD mutations
- auth and authorization
- deprecated fields
- subscription delivery
- batch loading
