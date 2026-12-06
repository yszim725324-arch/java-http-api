package example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;

public class StudentServer implements AutoCloseable {
    private final HttpServer server;
    private final ObjectMapper mapper = new ObjectMapper()
        .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
        .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private final List<Student> students = new ArrayList<>(
        List.of(new Student("001", "김학생", 90)));
    public StudentServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/hello", exchange -> {
            try (exchange) {
                if (!exchange.getRequestURI().getPath().equals("/hello")) {
                    send(exchange, 404, "text/plain", "Not found");
                } else if (!exchange.getRequestMethod().equals("GET")) {
                    exchange.getResponseHeaders().set("Allow", "GET");
                    send(exchange, 405, "text/plain", "Method not allowed");
                } else {
                    send(exchange, 200, "text/plain", "Hello, HTTP!");
                }
            }
        });
        server.createContext("/api/students", this::handleStudents);
        server.createContext("/", exchange -> {
            try (exchange) {
                send(exchange, 404, "text/plain", "Not found");
            }
        });
        server.start();
    }

    public URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort());
    }

    private void send(HttpExchange exchange, int status, String type, String text)
            throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    @Override
    public void close() {
        server.stop(0);
    }
    private void handleStudents(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!exchange.getRequestURI().getPath().equals("/api/students")) {
                send(exchange, 404, "text/plain", "Not found");
                return;
            }
            if (exchange.getRequestMethod().equals("GET")) {
                send(exchange, 200, "application/json", mapper.writeValueAsString(students));
                return;
            }
            if (exchange.getRequestMethod().equals("POST")) {
                create(exchange);
                return;
            }
            exchange.getResponseHeaders().set("Allow", "GET, POST");
            send(exchange, 405, "text/plain", "Method not allowed");
        }
    }
    private void create(HttpExchange exchange) throws IOException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.split(";", 2)[0].trim()
                .equalsIgnoreCase("application/json")) {
            send(exchange, 415, "text/plain", "Expected JSON");
            return;
        }
        byte[] body = exchange.getRequestBody().readNBytes(8193);
        if (body.length > 8192) {
            send(exchange, 413, "text/plain", "Request too large");
            return;
        }
        Student student;
        try {
            student = mapper.readValue(body, Student.class);
            if (student == null) { throw new IllegalArgumentException("Null student"); }
        } catch (IOException | IllegalArgumentException e) {
            send(exchange, 400, "text/plain", "Invalid student");
            return;
        }
        if (students.stream().anyMatch(s -> s.id().equals(student.id()))) {
            send(exchange, 409, "text/plain", "Duplicate ID");
            return;
        }
        // Exercise: omit persistence.
        send(exchange, 201, "application/json", mapper.writeValueAsString(student));
    }
}
