# JSON Placeholder Posts

Java MVP that downloads all posts from `https://jsonplaceholder.typicode.com/posts`
and saves each post as a separate JSON file in `output/posts`.

## Requirements

- Java 21+
- Maven 3.9+

## Run

```bash
mvn clean package
mvn exec:java
```

## Tests

```bash
mvn verify
```
