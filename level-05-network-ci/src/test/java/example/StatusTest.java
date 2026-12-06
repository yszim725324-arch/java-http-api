package example;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class StatusTest {
    @ParameterizedTest
    @ValueSource(strings = {"{broken", "null", "{\"id\":\"002\"}",
        "{\"id\":\"002\",\"name\":\"Lee\",\"score\":101}",
        "{\"id\":\"002\",\"name\":\"Lee\",\"score\":null}"})
    void malformedJsonReturns400(String json) throws Exception {
        assertEquals(400, post(json, "application/json"));
    }

    @Test
    void duplicateReturns409() throws Exception {
        try (StudentServer server = new StudentServer(0);
             StudentApi api = new StudentApi(server.baseUri(), Duration.ofSeconds(3))) {
            IOException error = assertThrows(IOException.class,
                () -> api.create(new Student("001", "Kim", 80)));
            assertEquals("HTTP 409", error.getMessage());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/missing", "/api/students/extra"})
    void unknownRouteReturns404(String path) throws Exception {
        try (StudentServer server = new StudentServer(0);
             HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(server.baseUri().resolve(path))
                .timeout(Duration.ofSeconds(3)).GET().build();
            assertEquals(404, client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
        }
    }

    @Test
    void unsupportedMethodReturns405() throws Exception {
        try (StudentServer server = new StudentServer(0);
             HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(server.baseUri().resolve("/api/students"))
                .timeout(Duration.ofSeconds(3)).DELETE().build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(405, response.statusCode());
            assertEquals("GET, POST", response.headers().firstValue("Allow").orElseThrow());
        }
    }

    @Test
    void wrongContentTypeReturns415() throws Exception {
        assertEquals(415, post("{}", "text/plain"));
    }

    @Test
    void oversizedBodyReturns413() throws Exception {
        assertEquals(413, post(" ".repeat(8193), "application/json"));
    }

    private int post(String body, String type) throws Exception {
        try (StudentServer server = new StudentServer(0);
             HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(server.baseUri().resolve("/api/students"))
                .timeout(Duration.ofSeconds(3)).header("Content-Type", type)
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
        }
    }
}
