package example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentTest {
    @Test
    void validatesRequiredFieldsAndScore() {
        assertThrows(IllegalArgumentException.class, () -> new Student(null, "Kim", 90));
        assertThrows(IllegalArgumentException.class, () -> new Student(" ", "Kim", 90));
        assertThrows(IllegalArgumentException.class, () -> new Student("001", null, 90));
        assertThrows(IllegalArgumentException.class, () -> new Student("001", " ", 90));
        assertThrows(IllegalArgumentException.class, () -> new Student("001", "Kim", -1));
        assertThrows(IllegalArgumentException.class, () -> new Student("001", "Kim", 101));
        assertEquals(0, new Student("001", "Kim", 0).score());
        assertEquals(100, new Student("001", "Kim", 100).score());
    }
}
