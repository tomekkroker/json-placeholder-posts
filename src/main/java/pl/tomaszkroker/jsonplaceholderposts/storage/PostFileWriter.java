package pl.tomaszkroker.jsonplaceholderposts.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import pl.tomaszkroker.jsonplaceholderposts.model.Post;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PostFileWriter implements PostWriter {

    private final ObjectMapper objectMapper;
    private final Path outputDirectory;

    public PostFileWriter(ObjectMapper objectMapper, Path outputDirectory) {
        this.objectMapper = objectMapper;
        this.outputDirectory = outputDirectory;
    }

    @Override
    public void write(Post post) {
        try {
            Files.createDirectories(outputDirectory);
            objectMapper.writeValue(resolveFilePath(post.id()).toFile(), post);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to save post with id " + post.id() + ".",
                    exception
            );
        }
    }

    Path resolveFilePath(int postId) {
        return outputDirectory.resolve(postId + ".json");
    }
}
