package pl.tomaszkroker.jsonplaceholderposts.storage;

import pl.tomaszkroker.jsonplaceholderposts.model.Post;

public interface PostWriter {

    void write(Post post);
}
