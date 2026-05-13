package pl.tomaszkroker.jsonplaceholderposts.model;

public record Post(
        int userId,
        int id,
        String title,
        String body
) {
}
