package com.example.graphqlspringbootdemo.common.config;

import com.example.graphqlspringbootdemo.author.model.Author;
import com.example.graphqlspringbootdemo.author.web.service.AuthorService;
import com.example.graphqlspringbootdemo.book.model.Book;
import com.example.graphqlspringbootdemo.common.context.RequestContext;
import graphql.GraphQLContext;
import graphql.language.StringValue;
import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.DataFetchingEnvironment;
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLScalarType;
import graphql.TypeResolutionEnvironment;
import org.dataloader.DataLoader;
import org.springframework.graphql.execution.DataLoaderRegistrar;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@Configuration
public class GraphQlInfrastructureConfig {

    private static final String REQUEST_CONTEXT_KEY = "requestContext";

    @org.springframework.context.annotation.Bean
    public GraphQLScalarType dateTimeScalar() {
        return GraphQLScalarType.newScalar()
                .name("DateTime")
                .description("ISO-8601 date/time scalar backed by java.time.Instant.")
                .coercing(new Coercing<Instant, String>() {
                    @Override
                    public String serialize(Object dataFetcherResult) throws CoercingSerializeException {
                        if (dataFetcherResult instanceof Instant instant) {
                            return instant.toString();
                        }
                        throw new CoercingSerializeException("Expected an Instant value.");
                    }

                    @Override
                    public Instant parseValue(Object input) throws CoercingParseValueException {
                        try {
                            return Instant.parse(input.toString());
                        } catch (DateTimeParseException ex) {
                            throw new CoercingParseValueException("Invalid ISO-8601 date/time: " + input, ex);
                        }
                    }

                    @Override
                    public Instant parseLiteral(Object input) throws CoercingParseLiteralException {
                        if (input instanceof StringValue stringValue) {
                            try {
                                return Instant.parse(stringValue.getValue());
                            } catch (DateTimeParseException ex) {
                                throw new CoercingParseLiteralException("Invalid ISO-8601 date/time: " + stringValue.getValue(), ex);
                            }
                        }
                        throw new CoercingParseLiteralException("DateTime literals must be strings.");
                    }
                })
                .build();
    }

    @org.springframework.context.annotation.Bean
    public RuntimeWiringConfigurer runtimeWiringConfigurer(GraphQLScalarType dateTimeScalar) {
        return builder -> {
            builder.scalar(dateTimeScalar);
            builder.type("CatalogItem", typeWiring -> typeWiring.typeResolver(this::resolveCatalogItemType));
            builder.type("SearchResult", typeWiring -> typeWiring.typeResolver(this::resolveSearchResultType));
        };
    }

    @org.springframework.context.annotation.Bean
    public DataLoaderRegistrar authorDataLoaderRegistrar(AuthorService authorService) {
        return (registry, graphQLContext) -> {
            DataLoader<String, Author> authorLoader = DataLoader.newDataLoader(keys ->
                    java.util.concurrent.CompletableFuture.completedFuture(authorService.findByIds(keys)));
            registry.register(Author.class.getName(), authorLoader);
        };
    }

    @org.springframework.context.annotation.Bean
    public WebGraphQlInterceptor requestContextInterceptor() {
        return (request, chain) -> {
            RequestContext requestContext = resolveRequestContext(request);
            request.configureExecutionInput((executionInput, builder) ->
                    builder.graphQLContext(Map.of(REQUEST_CONTEXT_KEY, requestContext)).build());
            return chain.next(request);
        };
    }

    private GraphQLObjectType resolveCatalogItemType(TypeResolutionEnvironment environment) {
        Object source = environment.getObject();
        if (source instanceof Book) {
            return environment.getSchema().getObjectType("Book");
        }
        if (source instanceof Author) {
            return environment.getSchema().getObjectType("Author");
        }
        throw new IllegalStateException("Unsupported CatalogItem type: " + source.getClass().getName());
    }

    private GraphQLObjectType resolveSearchResultType(TypeResolutionEnvironment environment) {
        return resolveCatalogItemType(environment);
    }

    private RequestContext resolveRequestContext(WebGraphQlRequest request) {
        String user = request.getHeaders().getFirst("X-User");
        String role = request.getHeaders().getFirst("X-Role");
        boolean authenticated = user != null && !user.isBlank();
        return new RequestContext(user != null ? user : "guest", role != null ? role : "USER", authenticated);
    }

    public static RequestContext requestContext(DataFetchingEnvironment environment) {
        GraphQLContext context = environment.getGraphQlContext();
        return context.get(REQUEST_CONTEXT_KEY);
    }
}
