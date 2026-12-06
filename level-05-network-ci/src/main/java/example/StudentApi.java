package example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class StudentApi implements AutoCloseable {
    private final URI uri;
    private final Duration timeout;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(2)).build();

    public StudentApi(URI baseUri, Duration timeout) {
        this.uri = baseUri.resolve("/api/students");
        this.timeout = timeout;
    }

    public List<Student> list() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout)
            .header("Accept", "application/json").GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        requireStatus(response, 200);
        return mapper.readValue(response.body(), new TypeReference<List<Student>>() {});
    }
    public Student create(Student student) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout)
            .header("Content-Type", "application/json").header("Accept", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(student))).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        requireStatus(response, 201);
        return mapper.readValue(response.body(), Student.class);
    }

    private void requireStatus(HttpResponse<String> response, int expected) throws IOException {
        if (response.statusCode() != expected) {
            throw new IOException("HTTP " + response.statusCode());
        }
    }

    @Override
    public void close() {
        client.close();
    }
}
