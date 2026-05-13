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

## Optional Arguments

```bash
mvn exec:java -Dexec.args="--output-dir=tmp/posts"
mvn exec:java -Dexec.args="--base-url=https://jsonplaceholder.typicode.com --output-dir=tmp/posts"
```

## Tests

```bash
mvn verify
```
