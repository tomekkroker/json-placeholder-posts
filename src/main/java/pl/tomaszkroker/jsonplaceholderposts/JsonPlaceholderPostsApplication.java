package pl.tomaszkroker.jsonplaceholderposts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import pl.tomaszkroker.jsonplaceholderposts.client.JsonPlaceholderClient;
import pl.tomaszkroker.jsonplaceholderposts.service.PostExportService;
import pl.tomaszkroker.jsonplaceholderposts.storage.PostFileWriter;

import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

public class JsonPlaceholderPostsApplication {

    private static final String DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com";
    private static final Path DEFAULT_OUTPUT_DIRECTORY = Path.of("output", "posts");
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);
    private static final Set<String> SUPPORTED_ARGUMENTS = Set.of("base-url", "output-dir");

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IllegalArgumentException exception) {
            System.err.println("Invalid input: " + exception.getMessage());
            printUsage();
            System.exit(2);
        } catch (RuntimeException exception) {
            System.err.println("Error: " + exception.getMessage());
            exception.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void run(String[] args) {
        Map<String, String> arguments = parseArguments(args);
        Path outputDirectory = Path.of(arguments.getOrDefault("output-dir",
                DEFAULT_OUTPUT_DIRECTORY.toString()));
        String baseUrl = arguments.getOrDefault("base-url", DEFAULT_BASE_URL);

        ObjectMapper objectMapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT);

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();

        JsonPlaceholderClient apiClient = new JsonPlaceholderClient(
                httpClient,
                objectMapper,
                baseUrl,
                REQUEST_TIMEOUT
        );

        PostFileWriter postFileWriter = new PostFileWriter(objectMapper, outputDirectory);
        PostExportService postExportService = new PostExportService(apiClient, postFileWriter);

        int exportedPosts = postExportService.exportPosts();
        System.out.printf(
                "Saved %d posts to %s%n",
                exportedPosts,
                outputDirectory.toAbsolutePath()
        );
    }

    private static Map<String, String> parseArguments(String[] args) {
        Map<String, String> arguments = new HashMap<>();

        for (String arg : args) {
            if (!arg.startsWith("--") || !arg.contains("=")) {
                throw new IllegalArgumentException("Unsupported argument: " + arg
                        + ". Use --base-url=<url> or --output-dir=<path>.");
            }

            String[] keyAndValue = arg.substring(2).split("=", 2);
            if (keyAndValue.length != 2 || keyAndValue[1].isBlank()) {
                throw new IllegalArgumentException("Argument requires a value: " + arg);
            }

            if (!SUPPORTED_ARGUMENTS.contains(keyAndValue[0])) {
                throw new IllegalArgumentException("Unsupported argument name: " + keyAndValue[0]
                        + ". Use --base-url=<url> or --output-dir=<path>.");
            }

            arguments.put(keyAndValue[0], keyAndValue[1]);
        }

        return arguments;
    }

    private static void printUsage() {
        System.err.println("Usage: --base-url=<url> --output-dir=<path>");
    }
}
