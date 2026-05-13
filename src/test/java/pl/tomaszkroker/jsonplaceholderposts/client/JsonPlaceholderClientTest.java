package pl.tomaszkroker.jsonplaceholderposts.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import pl.tomaszkroker.jsonplaceholderposts.model.Post;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonPlaceholderClientTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldFetchAndParsePosts() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/posts", exchange -> respond(exchange, 200,
                "[{\"userId\":1,\"id\":10,\"title\":\"title\",\"body\":\"body\"}]"));
        server.start();

        JsonPlaceholderClient client = new JsonPlaceholderClient(
                HttpClient.newBuilder().build(),
                new ObjectMapper(),
                "http://localhost:" + server.getAddress().getPort(),
                Duration.ofSeconds(2)
        );

        List<Post> posts = client.fetchPosts();

        assertEquals(List.of(new Post(1, 10, "title", "body")), posts);
    }

    @Test
    void shouldFailForUnexpectedStatusCode() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/posts", exchange -> respond(exchange, 500, "[]"));
        server.start();

        JsonPlaceholderClient client = new JsonPlaceholderClient(
                HttpClient.newBuilder().build(),
                new ObjectMapper(),
                "http://localhost:" + server.getAddress().getPort(),
                Duration.ofSeconds(2)
        );

        assertThrows(IllegalStateException.class, client::fetchPosts);
    }

    @Test
    void shouldFailForInvalidJsonResponse() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/posts", exchange -> respond(exchange, 200, "{invalid-json}"));
        server.start();

        JsonPlaceholderClient client = new JsonPlaceholderClient(
                HttpClient.newBuilder().build(),
                new ObjectMapper(),
                "http://localhost:" + server.getAddress().getPort(),
                Duration.ofSeconds(2)
        );

        assertThrows(RuntimeException.class, client::fetchPosts);
    }

    private static void respond(
            HttpExchange exchange,
            int statusCode,
            String body
    ) throws IOException {
        byte[] responseBody = body.getBytes();
        exchange.sendResponseHeaders(statusCode, responseBody.length);
        try (exchange; OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBody);
        }
    }
}
