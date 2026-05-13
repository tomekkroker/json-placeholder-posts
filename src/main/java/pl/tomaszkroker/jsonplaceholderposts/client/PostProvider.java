package pl.tomaszkroker.jsonplaceholderposts.client;

import pl.tomaszkroker.jsonplaceholderposts.model.Post;

import java.util.List;

public interface PostProvider {

    List<Post> fetchPosts();
}
