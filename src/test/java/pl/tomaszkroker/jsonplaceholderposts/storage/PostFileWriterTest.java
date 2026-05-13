package pl.tomaszkroker.jsonplaceholderposts.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.tomaszkroker.jsonplaceholderposts.model.Post;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostFileWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSavePostUsingPostIdAsFileName() throws Exception {
        PostFileWriter writer = new PostFileWriter(new ObjectMapper(), tempDir);
        Post post = new Post(1, 15, "title", "body");

        writer.write(post);

        Path savedFile = tempDir.resolve("15.json");
        assertTrue(Files.exists(savedFile));
        assertTrue(Files.size(savedFile) > 0);
        assertEquals(savedFile, writer.resolveFilePath(15));
    }
}
