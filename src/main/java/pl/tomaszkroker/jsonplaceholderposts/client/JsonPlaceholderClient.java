package pl.tomaszkroker.jsonplaceholderposts.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.tomaszkroker.jsonplaceholderposts.model.Post;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class JsonPlaceholderClient implements PostProvider {

    private static final String POSTS_PATH = "/posts";
    private static final TypeReference<List<Post>> POSTS_TYPE = new TypeReference<>() { };

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final Duration requestTimeout;

    public JsonPlaceholderClient(HttpClient httpClient, ObjectMapper objectMapper, String baseUrl,
                                 Duration requestTimeout) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
        this.requestTimeout = requestTimeout;
    }

    @Override
    public List<Post> fetchPosts() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + POSTS_PATH))
                .timeout(requestTimeout)
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to download posts from JSONPlaceholder.",
                    exception
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request for posts was interrupted.", exception);
        }

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Unexpected response status while downloading posts: "
                            + response.statusCode()
            );
        }

        try {
            return objectMapper.readValue(response.body(), POSTS_TYPE);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to parse posts response.", exception);
        }
    }
}
