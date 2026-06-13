# GraphQL Production Interview Guide

This guide is anchored on the Spring Boot GraphQL demo in this repository. It is intended for interview preparation, technical evaluation, and self-study. The questions progress from beginner to expert and focus on how to design GraphQL APIs for production, not just how to use the syntax.

The current demo is a useful reference because it already includes:
- schema-first GraphQL
- queries, mutations, and subscriptions
- objects, inputs, enums, interfaces, and unions
- fragments, custom scalars, pagination, filtering, and sorting
- request context and authorization
- batch loading for nested fields
- schema descriptions and deprecations

## How to use this guide

Read the questions in order. For each one, try to answer it before reading the model answer. If you can explain the answer clearly, back it up with the project examples, and identify the tradeoffs, you are approaching production-level understanding.

## Beginner Level

### 1. What problem does GraphQL solve, and why would a team choose it over REST?

**Answer**
GraphQL solves the problem of clients needing flexible, precise data retrieval. In a REST API, the server usually defines the shape of each endpoint response. That is simple, but it often leads to over-fetching or under-fetching. A client may need data from multiple REST endpoints or receive too much data in a single response. GraphQL changes that by letting the client ask for exactly the fields it needs from a single endpoint.

In this project, that is visible in queries like `books { id title author { name } }`. A client can ask for only `id` and `title`, or it can add nested author fields if needed. That flexibility is the core appeal of GraphQL.

GraphQL is not always the right choice. It adds schema design, resolver design, query execution, and more operational complexity. It is best when multiple client types need different views of the same domain, when frontend agility matters, or when aggregating data across services would otherwise be cumbersome.

**Why it matters in production**
Production teams use GraphQL when they want a contract that is explicit, flexible, and client-driven. That helps mobile, web, and partner clients move faster without forcing backend changes for every new response shape.

**Common weak answers**
People often say "GraphQL is just better REST" or "GraphQL removes all versioning problems". Both are too simplistic. GraphQL trades one set of problems for another. It improves data fetching flexibility, but it introduces query execution cost, schema governance, and security concerns.

**Follow-up prompts**
Explain over-fetching and under-fetching using the `books` query. Compare the cost of a REST endpoint returning fixed data versus a GraphQL query that selects only required fields.

### 2. What is a GraphQL schema, and why is schema-first development valuable?

**Answer**
The GraphQL schema is the contract. It defines the available queries, mutations, subscriptions, object types, input types, enums, interfaces, unions, and scalars. In this project, the schema is in `schema.graphqls`, and it describes everything a client can ask for.

Schema-first development means you design the contract before you implement the resolvers. That is valuable because it forces clarity. Teams can review the schema as an API design artifact, clients can plan around it, and tooling such as GraphiQL can introspect it automatically.

In production, schema-first development also encourages deliberate evolution. You can add descriptions, deprecations, and type safety at the contract level before writing the backend code.

**Why it matters in production**
The schema becomes the source of truth for both backend and frontend. It reduces ambiguity and makes the API self-documenting.

**Common weak answers**
A weak answer is to say the schema is just "a file". It is not just implementation detail. It is the public API. Another weak answer is to treat schema-first as optional boilerplate. In production, the schema is the thing you negotiate with consumers.

**Follow-up prompts**
Explain the difference between `type`, `input`, `enum`, `interface`, and `union`. Why does `BookInput` exist separately from `Book`?

### 3. What is the difference between queries, mutations, and subscriptions?

**Answer**
Queries are read operations. Mutations are write operations. Subscriptions are long-lived operations that push updates from server to client.

In this project:
- `books`, `authors`, `catalogItems`, `search`, and `booksPage` are queries.
- `createBook`, `updateBook`, `deleteBook`, `createAuthor`, `updateAuthor`, and `deleteAuthor` are mutations.
- `bookCreated` is a subscription that streams new book events.

Queries should usually be side-effect free. Mutations change state and should return a useful payload so the client can immediately update local state. Subscriptions are used when the client needs real-time updates, such as notifying a live dashboard when a new book is created.

**Why it matters in production**
Splitting read, write, and real-time operations helps you reason about caching, authorization, retries, idempotency, and transport behavior.

**Common weak answers**
People sometimes say mutations are just "POST requests" or that subscriptions are "like polling". That misses the semantics. GraphQL is defined by operation type, not by HTTP verb.

**Follow-up prompts**
When would you avoid subscriptions and use polling or webhooks instead? Should a mutation return the updated object or just a success flag?

### 4. What do nullability and `!` mean in GraphQL?

**Answer**
Nullability is one of the most important parts of GraphQL design. A field without `!` can be null. A field with `!` is non-null and must always resolve to a value. The same applies to lists and list elements.

In this schema, `BookPage.items` is `[Book!]!`, which means the page itself is never null, the list itself is never null, and no item in the list can be null. `BookInput.title` is `String!`, which means every book must have a title. `bookById(id: ID!): Book` returns a nullable `Book`, which is appropriate because the entity may not exist.

This contract is not cosmetic. It affects client behavior, server error handling, and schema evolution.

**Why it matters in production**
Good nullability design communicates certainty. It tells clients which data they can trust and which fields they must guard against.

**Common weak answers**
A weak answer is "non-null means required". That is only partially true. It is required in the contract, but it also changes how GraphQL propagates errors if a field fails to resolve.

**Follow-up prompts**
What happens if a non-null field resolver returns null? Why is a nullable return type for `bookById` safer than `Book!`?

### 5. What are input types, enums, and custom scalars?

**Answer**
Input types describe what the client can send. Enums restrict values to a controlled set. Custom scalars allow you to represent domain-specific values that are not well modeled by built-in primitives.

In this project:
- `BookInput`, `BookUpdateInput`, `AuthorInput`, `BookFilterInput`, and `BookSortInput` are input types.
- `Genre`, `SortDirection`, and `BookSortField` are enums.
- `DateTime` is a custom scalar backed by `java.time.Instant`.

This separation keeps the API explicit. The client knows what is allowed to be sent, and the server can validate it consistently.

**Why it matters in production**
Inputs, enums, and scalars are how you keep your contract stable and expressive. They prevent "stringly typed" APIs and make client tooling much better.

**Common weak answers**
Weak answers say "custom scalars are just string wrappers". That is incomplete. A good scalar enforces parsing, serialization, and validation at the schema boundary.

**Follow-up prompts**
Why does `BookInput` include `publishedAt: DateTime!` instead of a plain string? When should a custom scalar be preferred over an enum?

### 6. What is introspection, and how do GraphiQL-like tools use it?

**Answer**
Introspection is GraphQL’s ability to expose its own schema at runtime. A client can query the schema itself to discover types, fields, inputs, enums, descriptions, and deprecations. Tools such as GraphiQL use introspection to render documentation, autocomplete fields, and help users explore the API.

In this project, the local browser explorer loads the live schema from `POST /graphql` and renders types such as `Query`, `Mutation`, `Book`, `Author`, `CatalogItem`, and `SearchResult`.

**Why it matters in production**
Introspection is a huge productivity feature. It reduces guesswork, accelerates onboarding, and makes client-side tool support possible.

**Common weak answers**
People often say "introspection is only for debugging". In reality, it is core to developer experience. The only caution is that you may want to disable or restrict it in some production environments depending on security policy.

**Follow-up prompts**
What information can a client learn from introspection? How would you document a deprecated field in the schema?

## Intermediate Level

### 7. How does GraphQL resolve nested fields like `Book.author`?

**Answer**
GraphQL resolves fields independently. The top-level query returns `Book` objects, and then the field resolver for `Book.author` is called for each requested book. In this project, the `Book` type has an `author` field that is resolved separately from the book lookup.

This is where GraphQL becomes powerful but also where performance issues can appear. Nested resolution is natural, but each nested field may require more work than it seems at first glance.

**Why it matters in production**
Nested resolution is the core execution model. If you understand it, you can reason about performance, batching, authorization, and error handling.

**Common weak answers**
A weak answer is to assume GraphQL "fetches everything in one go". It does not. It executes the selection set field by field.

**Follow-up prompts**
Why is `Book.author` a good candidate for batching? What would happen if each book resolver made its own database call?

### 8. What is the N+1 problem, and how does batching/DataLoader help?

**Answer**
The N+1 problem happens when one query causes one lookup for the parent data plus one lookup per child item. For example, fetching 20 books and resolving each `author` separately can produce 21 data accesses. That scales poorly.

DataLoader solves this by batching loads into a single request per key set. In this project, the book-author relationship is batched so nested author resolution does not require one lookup per book.

**Why it matters in production**
This is one of the most common performance traps in GraphQL. Teams that ignore it often build APIs that look elegant but perform badly under load.

**Common weak answers**
Weak answers say "just cache it". Caching alone is not enough. You need batching, request-scoped loading, and often careful key design.

**Follow-up prompts**
What is the difference between caching and batching? Why is request-scoped batching safer than a global cache?

### 9. How do fragments, interfaces, and unions work together?

**Answer**
Fragments let a client reuse a selection set. Interfaces and unions let the schema represent polymorphic data. In this project, `CatalogItem` is an interface, `SearchResult` is a union, and the client can use fragments to request type-specific fields.

A query like `catalogItems { __typename ...CatalogItemFields ... on Author { name } ... on Book { title } }` demonstrates the pattern. The fragment handles shared fields, `__typename` reveals the concrete type, and inline fragments access type-specific fields.

**Why it matters in production**
Polymorphism is common in real APIs. Search results, activity feeds, notifications, and mixed catalogs often need fragments and unions. Good interview answers should explain both the schema-side modeling and the client-side query shape.

**Common weak answers**
Weak answers treat fragments as a syntax trick. They are not. They are a core tool for reusable, readable, and type-safe queries.

**Follow-up prompts**
When would you use an interface instead of a union? Why is `__typename` useful for frontend state normalization?

### 10. How should you design pagination, filtering, and sorting in GraphQL?

**Answer**
Pagination, filtering, and sorting should be explicit in the schema. The demo uses `booksPage(page, size, filter, sort)` with a `BookPage` response. This is easy to understand and practical for a learning project.

In production, you should choose between offset pagination and cursor-based pagination based on your data model and traffic patterns. Filtering should be constrained and typed. Sorting should be explicit, not arbitrary strings.

**Why it matters in production**
This area affects user experience, query performance, and consistency under concurrent updates.

**Common weak answers**
Weak answers add a giant `filter: String` or `sort: String`. That is hard to validate, hard to document, and hard to optimize.

**Follow-up prompts**
When is offset pagination acceptable? When do you need cursor pagination? What tradeoffs does each one introduce?

### 11. How do you design GraphQL errors for clients?

**Answer**
GraphQL can return partial data plus errors. That makes error design more subtle than in REST. You need to distinguish between client errors, validation errors, authorization errors, not-found cases, and backend failures.

In this project, missing entities return a structured GraphQL error, validation failures are translated to GraphQL-friendly responses, and unauthorized access is surfaced clearly. That is preferable to leaking raw exceptions.

**Why it matters in production**
Good errors improve client behavior and reduce support load. Bad error design makes GraphQL feel unpredictable.

**Common weak answers**
A weak answer is "GraphQL always returns 200". That is not the full story. The HTTP status may be 200, but the GraphQL response can still contain meaningful errors.

**Follow-up prompts**
Should not-found be an error or nullable data? How should the server mask internal exceptions?

### 12. How do you test a GraphQL API effectively?

**Answer**
You should test GraphQL at multiple layers. Schema-level tests verify the contract. Resolver or service tests verify business logic. Integration tests execute real GraphQL documents. For subscriptions, you should test the streaming behavior separately. For auth, you should test both the positive and negative paths.

This project uses integration tests to cover nested queries, fragments, custom scalars, pagination, subscriptions, auth, and batching. That is a good baseline for production because it validates the actual GraphQL behavior rather than just unit-level code.

**Why it matters in production**
GraphQL failures often arise at the boundary between schema, resolver, and transport. Integration tests catch contract drift early.

**Common weak answers**
Weak answers rely only on unit tests or only on manual Postman checks. That does not prove the API contract works end to end.

**Follow-up prompts**
Which tests would you keep fast and local, and which ones would you run in CI only?

### 13. How should auth and request context be modeled in GraphQL?

**Answer**
GraphQL needs a request context so resolvers can make authorization decisions. In this project, headers such as `X-User` and `X-Role` are translated into a request context, which resolvers can access to enforce admin-only behavior.

This is the right pattern conceptually even if the production identity provider is more sophisticated. The important part is that authorization is checked close to the data, not just at the edge.

**Why it matters in production**
GraphQL often exposes many fields through one endpoint. Without request context, you cannot make fine-grained access decisions.

**Common weak answers**
Weak answers assume a single API gateway check is enough. In reality, field-level and operation-level authorization still matter.

**Follow-up prompts**
What belongs in request context? What should never be trusted from client headers alone?

## Advanced Level

### 14. What makes a GraphQL schema production-ready?

**Answer**
A production-ready schema is explicit, stable, discoverable, and evolvable. It uses descriptive names, avoids vague inputs, documents fields and deprecations, distinguishes between nullable and non-nullable values carefully, and models real use cases instead of one-off endpoints.

In the demo, the schema includes descriptions for core types, deprecations for legacy fields, typed filtering and sorting, and a custom scalar for timestamps. Those are the kinds of design choices that show maturity.

**Why it matters in production**
The schema is your contract. If it is unclear, your clients will be confused. If it is too loose, you will not be able to evolve it safely.

**Common weak answers**
Weak answers focus only on whether the schema compiles. Production design is about semantic quality, not just syntactic validity.

**Follow-up prompts**
What makes a field worth documenting? When would you reject a schema change even if it is backwards compatible technically?

### 15. How do deprecations and breaking changes work in GraphQL?

**Answer**
GraphQL strongly encourages additive evolution. Instead of removing a field immediately, you mark it deprecated, provide a replacement, and give clients time to migrate. In the demo, `Book.legacyTitle` and `Author.legacyName` are deprecated in favor of `title` and `name`.

Breaking changes should be rare and deliberate. Removing fields, renaming fields, or changing nullability can break clients. Better practice is to evolve the schema with new fields, then deprecate and later remove old ones after a safe migration window.

**Why it matters in production**
Consumers often move at different speeds. Deprecation is how you maintain trust while evolving the API.

**Common weak answers**
Weak answers say "GraphQL does not version". That is half true. GraphQL often avoids URI versioning, but it absolutely still needs change management.

**Follow-up prompts**
How would you communicate a deprecation to client teams? How long would you keep a deprecated field around?

### 16. How should authorization be applied in a GraphQL API?

**Answer**
Authorization should be applied at the correct granularity. Sometimes the entire operation is protected, sometimes only a field is protected, and sometimes the rule depends on the record being accessed. In this project, `adminStats` and `deleteAuthor` require admin access.

Good GraphQL authorization is context-aware and field-aware. It should not rely only on a single edge gateway rule because GraphQL exposes many data paths through one endpoint.

**Why it matters in production**
If a GraphQL API is not carefully authorized, the single endpoint can become a data exposure risk.

**Common weak answers**
A weak answer is to put all auth in the controller and forget field-level rules. Another weak answer is to trust a header without a real identity system.

**Follow-up prompts**
How would you protect only the `bio` field but not the rest of `Author`? How would you express ownership-based authorization?

### 17. How should subscriptions be designed and operated?

**Answer**
Subscriptions are not just another query. They introduce a long-lived connection, a streaming transport, connection lifecycle concerns, backpressure considerations, and often a different operational model. In the demo, `bookCreated` is a simple real-time event stream.

For production, you need to decide the transport protocol, authentication strategy, event fanout model, and how to scale multiple subscription instances. You also need to think about reconnect behavior, event loss, and whether the subscription is derived from durable events or in-memory notifications.

**Why it matters in production**
Subscriptions are powerful, but they are operationally expensive. They should be adopted intentionally.

**Common weak answers**
Weak answers treat subscriptions as "just another query over WebSocket". The runtime and scaling implications are much bigger than that.

**Follow-up prompts**
What happens if the server restarts? How would you handle missed events or replay?

### 18. How do you protect a GraphQL backend from expensive queries?

**Answer**
GraphQL’s flexibility can be abused. A client can ask for deeply nested selection sets, huge lists, or very expensive resolvers. Production systems need query depth limits, complexity limits, timeouts, batching, and sometimes persisted queries or allowlists.

The schema should also be designed to avoid unbounded traversal. Pagination should be required for large lists. Expensive fields should be carefully reviewed. Resolver logic should avoid accidental fanout.

**Why it matters in production**
GraphQL can create denial-of-service risks if you do not bound its execution cost.

**Common weak answers**
Weak answers say "our backend is fast enough" or "the frontend will not do that". You cannot rely on client discipline alone.

**Follow-up prompts**
Would you enforce complexity at the gateway or in the GraphQL server? How would you reject a query that is too expensive?

### 19. What are the main caching strategies in GraphQL?

**Answer**
Caching in GraphQL is harder than in REST because the response shape is client-driven. You may cache at the HTTP layer for public queries, at the resolver layer for shared data, at the DataLoader level for request-scoped batching, or in application caches for stable lookups.

The right strategy depends on access patterns. A query like `serverTime` should not be cached the same way as a book catalog lookup. Public, stable data can often be cached more aggressively than personalized or permissioned data.

**Why it matters in production**
Caching can dramatically improve latency and cost, but the wrong cache can produce stale or unauthorized data.

**Common weak answers**
Weak answers assume GraphQL cannot be cached. It can be, but the strategy is more nuanced than with fixed REST endpoints.

**Follow-up prompts**
What can DataLoader cache safely? When would you disable caching to avoid stale authorization decisions?

### 20. How do you design GraphQL APIs for observability and operations?

**Answer**
You should observe GraphQL at several levels: request volume, latency, resolver timing, error rates, and query shape patterns. It is useful to know which operations are most expensive and which fields are hot spots.

For production, you want structured logs, trace IDs, resolver metrics, error classification, and enough context to diagnose slow or failing queries. Because one GraphQL endpoint serves many operations, observability is essential.

**Why it matters in production**
When one endpoint serves everything, you need better instrumentation than in a simple REST service.

**Common weak answers**
Weak answers log only the HTTP request path. That is not enough because the same path carries many different operations.

**Follow-up prompts**
What metrics would you put on a dashboard? How would you identify the top 10 slowest GraphQL operations?

## Expert Level

### 21. How would you design a GraphQL API for a large production system?

**Answer**
I would start from domain boundaries, not from transport. I would identify stable aggregates, common client use cases, and the smallest schema that can serve those use cases well. Then I would design types, interfaces, and unions to match the domain rather than forcing the domain into generic shapes.

I would also separate concerns clearly:
- query/read models for fetching data
- mutation/write models for changing data
- subscriptions for real-time signals
- authorization rules at the appropriate field or operation level
- DataLoader and caching for execution efficiency

For a large production system, I would keep the schema discoverable but opinionated. I would avoid generic "catch-all" inputs, arbitrary string filters, and deep object graphs that are hard to secure or optimize.

This demo provides a small example of that thinking. `CatalogItem` models shared behavior, `SearchResult` shows polymorphism, `BookPage` makes pagination explicit, and `adminStats` shows how to isolate privileged operations.

**Why it matters in production**
At scale, GraphQL is as much about API governance as it is about syntax. Good design keeps the schema usable for years.

**Common weak answers**
Weak answers start from controllers or database tables. Strong answers start from client use cases and domain boundaries.

**Follow-up prompts**
How would you keep the schema manageable as the number of teams grows? How would you stop the schema from becoming a junk drawer?

### 22. How would you evolve this demo toward a real production service?

**Answer**
The next step would be persistence, likely with JPA or a document store depending on the domain. Then I would introduce transaction boundaries, stable IDs, and stronger operational concerns. I would also add proper identity integration, a real event bus for subscriptions, and stronger pagination and filtering patterns.

I would keep the GraphQL contract stable while swapping the backing implementation. That is the point of the current demo: the schema and resolver design are already separate enough that the storage layer can change without rewriting the API contract.

**Why it matters in production**
Mature GraphQL systems evolve the implementation underneath a stable contract.

**Common weak answers**
Weak answers think the demo is "toy code" and miss the architecture lesson. The important part is the contract and execution model, not the in-memory store.

**Follow-up prompts**
Which parts of the current demo would you keep unchanged if you added a database? Which parts would you refactor first?

### 23. When would you use federation, and what are the tradeoffs?

**Answer**
Federation is useful when multiple teams own different parts of a graph and need to compose them into one client-facing API. It can help with organizational scale, domain ownership, and independent deployability.

The tradeoff is complexity. Federation adds composition rules, service boundaries, entity resolution, and additional operational overhead. You should not use federation just because it sounds modern. Use it when the organizational structure truly needs it.

**Why it matters in production**
Many GraphQL systems eventually hit organizational scale problems, not just technical scale problems. Federation is one possible response, but it is not free.

**Common weak answers**
Weak answers either ignore federation entirely or propose it as the default for every GraphQL system. The right answer is conditional.

**Follow-up prompts**
What is the difference between a monolithic graph and a federated graph? What governance problems does federation solve and create?

### 24. How would you handle schema governance in a large organization?

**Answer**
I would treat the schema as a product. That means review processes, ownership, naming conventions, deprecation policy, documentation standards, and automated checks. I would also define rules for complexity limits, breaking changes, and required descriptions.

The most effective governance model is one that helps teams move quickly without letting the schema degrade. The schema should be reviewable by both API designers and client developers.

**Why it matters in production**
Without governance, GraphQL can become cluttered, inconsistent, and dangerous to evolve.

**Common weak answers**
Weak answers make governance sound like bureaucracy. In practice, good governance reduces ambiguity and rework.

**Follow-up prompts**
What checks would you automate in CI? Who owns schema review in a multi-team setup?

### 25. What are the hardest mistakes senior engineers make in GraphQL?

**Answer**
The most common senior-level mistakes are not about syntax. They are architectural:

- Treating GraphQL like a simple transport wrapper instead of a contract
- Ignoring authorization because there is only one endpoint
- Underestimating N+1 and resolver fanout
- Letting the schema become too generic and ungoverned
- Failing to design for deprecation and evolution
- Using subscriptions without planning for operational scale
- Overvaluing flexibility and undervaluing predictability

A strong senior engineer knows that GraphQL design is a balance. The schema must be expressive enough for clients, constrained enough for operations, and stable enough for long-term evolution.

**Why it matters in production**
These mistakes are expensive. They lead to performance incidents, security issues, and schema debt.

**Common weak answers**
A weak senior answer is to focus only on the frontend benefit. Production GraphQL is a full-stack and platform problem.

**Follow-up prompts**
Which mistake is most dangerous in a regulated or high-traffic system? How would you detect it early?

## What strong candidates should demonstrate

At a beginner level, a strong candidate can explain the schema, operations, types, and why GraphQL exists.

At a mid-level, a strong candidate can explain nested resolution, fragments, interfaces, unions, nullability, custom scalars, and the basics of auth and pagination.

At a senior level, a strong candidate can design production schemas, avoid N+1 problems, structure errors, think about authorization boundaries, and explain how to test the API end to end.

At an expert level, a strong candidate can discuss query cost, caching, observability, subscriptions, schema governance, federation, and long-term evolution tradeoffs. They should be able to defend design decisions and identify failure modes before they become incidents.

## Self-assessment checklist

Use the current demo and try to answer each question without looking at the guide.

- Explain the difference between `Query`, `Mutation`, and `Subscription`
- Explain why `BookInput` is separate from `Book`
- Explain `!` and nullable fields
- Explain `CatalogItem` and `SearchResult`
- Explain how `__typename` helps clients
- Explain the role of `DateTime`
- Explain how `Book.author` is resolved efficiently
- Explain the N+1 problem
- Explain how pagination is represented in `BookPage`
- Explain how authorization works in `adminStats`
- Explain how deprecations help schema evolution
- Explain how you would test `bookCreated` in a real client
- Explain what you would add before calling this a production GraphQL service
