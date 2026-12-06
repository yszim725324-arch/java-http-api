package example;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentApiTest {
    @Test
    void getStudents() throws Exception {
        try (StudentServer server = new StudentServer(0);
             StudentApi api = new StudentApi(server.baseUri(), Duration.ofSeconds(3))) {
            assertEquals(List.of(new Student("001", "김학생", 90)), api.list());
        }
    }
}
