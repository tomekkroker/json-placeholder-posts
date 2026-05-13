package pl.tomaszkroker.jsonplaceholderposts.service;

import pl.tomaszkroker.jsonplaceholderposts.client.PostProvider;
import pl.tomaszkroker.jsonplaceholderposts.model.Post;
import pl.tomaszkroker.jsonplaceholderposts.storage.PostWriter;

import java.util.List;

public class PostExportService {

    private final PostProvider postProvider;
    private final PostWriter postWriter;

    public PostExportService(PostProvider postProvider, PostWriter postWriter) {
        this.postProvider = postProvider;
        this.postWriter = postWriter;
    }

    public int exportPosts() {
        List<Post> posts = postProvider.fetchPosts();

        for (Post post : posts) {
            postWriter.write(post);
        }

        return posts.size();
    }
}
