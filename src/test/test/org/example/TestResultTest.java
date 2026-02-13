package test.org.example;

import org.example.TestResult;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class TestResultTest {

    @Test
    public void testConstructorAndGetters() {
        LocalDate date = LocalDate.of(2023, 10, 1);
        TestResult result = new TestResult(1, "HIV", "Negative", date);

        assertEquals("HIV", result.getTestType());
        assertEquals("Negative", result.getResult());
        assertEquals(date, result.getLocalDate());
    }

    @Test
    public void testConstructorWithDefaultDate() {
        TestResult result = new TestResult(2, "Chlamydia", "Positive");

        assertEquals("Chlamydia", result.getTestType());
        assertEquals("Positive", result.getResult());
        assertNotNull(result.getLocalDate());
        assertEquals(LocalDate.now(), result.getLocalDate());
    }
}
