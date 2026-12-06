package example;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HelloClientTest {
    @Test
    void getHello() throws Exception {
        try (StudentServer server = new StudentServer(0)) {
            assertEquals("Hello, HTTP!", new HelloClient().get(server.baseUri().resolve("/hello")));
        }
    }

    @Test
    void prefixIsNotExactPath() throws Exception {
        try (StudentServer server = new StudentServer(0)) {
            IOException error = assertThrows(IOException.class,
                () -> new HelloClient().get(server.baseUri().resolve("/hello/extra")));
            assertEquals("HTTP 404", error.getMessage());
        }
    }

    @Test
    void helloRejectsPost() throws Exception {
        try (StudentServer server = new StudentServer(0);
             HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(server.baseUri().resolve("/hello"))
                .timeout(Duration.ofSeconds(3)).POST(HttpRequest.BodyPublishers.noBody()).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(405, response.statusCode());
            assertEquals("GET", response.headers().firstValue("Allow").orElseThrow());
        }
    }
}
