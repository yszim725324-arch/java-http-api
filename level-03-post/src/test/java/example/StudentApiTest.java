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

    @Test
    void createStudent() throws Exception {
        try (StudentServer server = new StudentServer(0);
             StudentApi api = new StudentApi(server.baseUri(), Duration.ofSeconds(3))) {
            Student student = new Student("002", "Lee", 80);
            assertEquals(student, api.create(student));
            assertTrue(api.list().contains(student));
            assertEquals(2, api.list().size());
        }
    }

    @Test
    void newServerHasIndependentState() throws Exception {
        try (StudentServer server = new StudentServer(0);
             StudentApi api = new StudentApi(server.baseUri(), Duration.ofSeconds(3))) {
            api.create(new Student("002", "Lee", 80));
        }
        try (StudentServer server = new StudentServer(0);
             StudentApi api = new StudentApi(server.baseUri(), Duration.ofSeconds(3))) {
            assertEquals(1, api.list().size());
        }
    }
}
