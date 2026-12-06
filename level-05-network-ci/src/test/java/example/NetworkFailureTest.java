package example;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NetworkFailureTest {
    @Test
    void serviceUnavailable() throws Exception {
        HttpServer stub = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        stub.createContext("/api/students", exchange -> {
            try (exchange) { exchange.sendResponseHeaders(503, -1); }
        });
        stub.start();
        try (StudentApi api = new StudentApi(uri(stub), Duration.ofSeconds(3))) {
            IOException error = assertThrows(IOException.class, api::list);
            assertEquals("HTTP 503", error.getMessage());
        } finally {
            stub.stop(0);
        }
    }

    @Test
    void requestTimeout() throws Exception {
        HttpServer stub = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        stub.createContext("/api/students", exchange -> {
            try (exchange) {
                try { Thread.sleep(2000); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                exchange.sendResponseHeaders(200, -1);
            }
        });
        stub.start();
        try (StudentApi api = new StudentApi(uri(stub), Duration.ofMillis(300))) {
            assertThrows(HttpTimeoutException.class, api::list);
        } finally {
            stub.stop(0);
        }
    }

    private URI uri(HttpServer stub) {
        return URI.create("http://127.0.0.1:" + stub.getAddress().getPort());
    }
}
