package com.example.graphqlspringbootdemo;

import com.example.graphqlspringbootdemo.author.web.service.AuthorService;
import com.example.graphqlspringbootdemo.book.web.input.BookInput;
import com.example.graphqlspringbootdemo.book.web.input.Genre;
import com.example.graphqlspringbootdemo.book.web.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GraphqlApiTests {

    @Autowired
    ExecutionGraphQlService executionGraphQlService;

    @Autowired
    BookService bookService;

    @Autowired
    AuthorService authorService;

    @LocalServerPort
    int port;

    @Test
    void canQueryBooksWithNestedAuthorUsingBatchLoader() {
        authorService.resetBatchLoadCount();

        ExecutionGraphQlServiceTester.create(executionGraphQlService)
                .document("""
                query {
                  books {
                    id
                    title
                    author {
                      name
                    }
                  }
                }
                """)
                .execute()
                .path("books[0].title").hasValue()
                .path("books[0].author.name").hasValue();

        assertThat(authorService.getBatchLoadCount()).isEqualTo(1);
    }

    @Test
    void canUseInterfacesUnionsAndFragments() {
        ExecutionGraphQlServiceTester.create(executionGraphQlService)
                .document("""
                query {
                  catalogItems {
                    __typename
                    ...CatalogItemFields
                    ... on Author {
                      name
                    }
                    ... on Book {
                      title
                    }
                  }
                }
                fragment CatalogItemFields on CatalogItem {
                  id
                  label
                }
                """)
                .execute()
                .path("catalogItems[0].__typename").entity(String.class).isEqualTo("Author")
                .path("catalogItems[0].label").entity(String.class).isEqualTo("Ava Stone")
                .path("catalogItems[0].name").entity(String.class).isEqualTo("Ava Stone");
    }

    @Test
    @DirtiesContext
    void canParseAndSerializeCustomDateTimeScalar() {
        String publishedAt = "2026-06-01T00:00:00Z";

        ExecutionGraphQlServiceTester.create(executionGraphQlService)
                .document("""
                mutation CreateBook($input: BookInput!) {
                  createBook(input: $input) {
                    id
                    title
                    publishedAt
                  }
                }
                """)
                .variable("input", Map.of(
                        "title", "Testing GraphQL Scalars",
                        "description", "Created from an integration test.",
                        "pages", 180,
                        "publicationYear", 2026,
                        "publishedAt", publishedAt,
                        "genre", "TECHNOLOGY",
                        "authorId", "1"))
                .execute()
                .path("createBook.title").entity(String.class).isEqualTo("Testing GraphQL Scalars")
                .path("createBook.publishedAt").entity(String.class).satisfies(value ->
                        assertThat(Instant.parse(value)).isEqualTo(Instant.parse(publishedAt)));
    }

    @Test
    void supportsPaginationFilteringAndSorting() {
        ExecutionGraphQlServiceTester.create(executionGraphQlService)
                .document("""
                query {
                  booksPage(page: 0, size: 1, filter: { genre: TECHNOLOGY }, sort: { field: TITLE, direction: DESC }) {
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
                """)
                .execute()
                .path("booksPage.page").entity(Integer.class).isEqualTo(0)
                .path("booksPage.size").entity(Integer.class).isEqualTo(1)
                .path("booksPage.totalElements").entity(Integer.class).isEqualTo(2)
                .path("booksPage.totalPages").entity(Integer.class).isEqualTo(2)
                .path("booksPage.hasNext").entity(Boolean.class).isEqualTo(true)
                .path("booksPage.items[0].title").entity(String.class).isEqualTo("Spring GraphQL in Action");
    }

    @Test
    void canStreamSubscriptions() {
        var subscription = ExecutionGraphQlServiceTester.create(executionGraphQlService)
                .document("""
                subscription {
                  bookCreated {
                    id
                    title
                  }
                }
                """)
                .executeSubscription()
                .toFlux("bookCreated", com.example.graphqlspringbootdemo.book.model.Book.class);

        StepVerifier.create(subscription)
                .then(() -> bookService.create(new BookInput(
                        "Reactive GraphQL",
                        "Published through a subscription test.",
                        200,
                        2026,
                        Instant.parse("2026-06-02T00:00:00Z"),
                        Genre.TECHNOLOGY,
                        "1")))
                .assertNext(book -> assertThat(book.title()).isEqualTo("Reactive GraphQL"))
                .thenCancel()
                .verify(Duration.ofSeconds(5));
    }

    @Test
    void exposesAdminDataOnlyToAuthenticatedAdmins() {
        HttpGraphQlTester tester = httpTester(null, null);

        tester.document("""
                query {
                  adminStats {
                    bookCount
                    authorCount
                    requestedBy
                  }
                }
                """)
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors)
                        .extracting(error -> error.getMessage())
                        .anyMatch(message -> message.contains("Authentication is required")));
    }

    @Test
    void rejectsNonAdminDeletionAttempts() {
        HttpGraphQlTester tester = httpTester("alice", "USER");

        tester.document("""
                mutation {
                  deleteAuthor(id: "1")
                }
                """)
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors)
                        .extracting(error -> error.getMessage())
                        .anyMatch(message -> message.contains("Admin role is required")));
    }

    @Test
    void returnsAdminStatsForAuthenticatedAdmins() {
        HttpGraphQlTester tester = httpTester("admin", "ADMIN");

        tester.document("""
                query {
                  adminStats {
                    bookCount
                    authorCount
                    requestedBy
                  }
                }
                """)
                .execute()
                .path("adminStats.requestedBy").entity(String.class).isEqualTo("admin")
                .path("adminStats.bookCount").entity(Integer.class).satisfies(count ->
                        assertThat(count).isGreaterThan(0));
    }

    private HttpGraphQlTester httpTester(String user, String role) {
        WebTestClient.Builder clientBuilder = WebTestClient.bindToServer();
        HttpGraphQlTester.Builder<?> testerBuilder = HttpGraphQlTester.builder(clientBuilder)
                .url("http://localhost:" + port + "/graphql");
        if (user != null) {
            testerBuilder.header("X-User", user);
        }
        if (role != null) {
            testerBuilder.header("X-Role", role);
        }
        return testerBuilder.build();
    }
}
