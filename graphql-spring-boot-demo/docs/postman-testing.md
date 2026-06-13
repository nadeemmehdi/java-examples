# Postman Testing Guide

This guide shows how to test the demo with Postman.

## 1. HTTP GraphQL requests

Use a normal `POST` request for queries and mutations.

- URL: `http://localhost:8080/graphql`
- Header: `Content-Type: application/json`

Example query:

```json
{
  "query": "query { books { id title genre publicationYear author { id name bio } } }"
}
```

Example mutation:

```json
{
  "query": "mutation { createAuthor(input: { name: \"Maya Patel\", bio: \"Writes about distributed systems.\" }) { id name bio } }"
}
```

## 2. Authenticated HTTP requests

For admin-only operations, add these headers:

```http
X-User: admin
X-Role: ADMIN
Content-Type: application/json
```

Example protected query:

```json
{
  "query": "query { adminStats { bookCount authorCount requestedBy } }"
}
```

Example protected mutation:

```json
{
  "query": "mutation { deleteAuthor(id: \"2\") }"
}
```

## 3. WebSocket subscription testing

Postman WebSocket support is separate from HTTP requests. Use a WebSocket request, not a normal HTTP request.

### Connect

1. Create a new `WebSocket Request`.
2. Connect to:

```text
ws://localhost:8080/graphql
```

3. If Postman exposes a subprotocol field, set it to:

```text
graphql-transport-ws
```

### Initialize the connection

After connecting, send this text frame:

```json
{"type":"connection_init","payload":{}}
```

You should receive an acknowledgement message back from the server.

### Start the subscription

Send this text frame:

```json
{
  "id": "1",
  "type": "subscribe",
  "payload": {
    "query": "subscription { bookCreated { id title genre publishedAt } }"
  }
}
```

Keep the WebSocket tab open.

### Trigger the event

In a separate HTTP request in Postman, create a book:

```json
{
  "query": "mutation { createBook(input: { title: \"Subscription Book\", description: \"Triggers a subscription.\", pages: 210, publicationYear: 2026, publishedAt: \"2026-06-03T00:00:00Z\", genre: TECHNOLOGY, authorId: \"1\" }) { id title } }"
}
```

### Expected result

The WebSocket request should receive a message containing the new `bookCreated` payload.

## 4. Troubleshooting

- If the connection fails immediately, verify that the app log shows `GraphQL endpoint WebSocket /graphql`.
- If the server does not acknowledge the connection, check that Postman is using `graphql-transport-ws` as the subprotocol.
- If no event arrives, keep the WebSocket tab open and make sure the create-book mutation succeeds.
- If you get a 404, you used `http://` instead of `ws://` or hit the wrong path.

## 5. Recommended test order

1. Query `books`
2. Query `catalogItems` with fragments
3. Query `booksPage`
4. Run `createBook`
5. Run `adminStats` with and without admin headers
6. Open a WebSocket request and test `bookCreated`
