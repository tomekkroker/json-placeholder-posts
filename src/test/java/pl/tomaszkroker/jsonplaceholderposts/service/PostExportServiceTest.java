package pl.tomaszkroker.jsonplaceholderposts.service;

import org.junit.jupiter.api.Test;
import pl.tomaszkroker.jsonplaceholderposts.client.PostProvider;
import pl.tomaszkroker.jsonplaceholderposts.model.Post;
import pl.tomaszkroker.jsonplaceholderposts.storage.PostWriter;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PostExportServiceTest {

    @Test
    void shouldExportAllFetchedPosts() {
        List<Post> posts = List.of(
                new Post(1, 1, "first", "body-1"),
                new Post(1, 2, "second", "body-2")
        );
        StubPostProvider client = new StubPostProvider(posts);
        RecordingPostWriter writer = new RecordingPostWriter();
        PostExportService service = new PostExportService(client, writer);

        int exportedPosts = service.exportPosts();

        assertEquals(2, exportedPosts);
        assertEquals(posts, writer.writtenPosts());
    }

    private static final class StubPostProvider implements PostProvider {

        private final List<Post> posts;

        private StubPostProvider(List<Post> posts) {
            this.posts = posts;
        }

        @Override
        public List<Post> fetchPosts() {
            return posts;
        }
    }

    private static final class RecordingPostWriter implements PostWriter {

        private final List<Post> writtenPosts = new ArrayList<>();

        @Override
        public void write(Post post) {
            writtenPosts.add(post);
        }

        private List<Post> writtenPosts() {
            return writtenPosts;
        }
    }
}
