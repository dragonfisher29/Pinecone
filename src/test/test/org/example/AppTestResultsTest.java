package test.org.example;

import org.example.AppTestResults;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class AppTestResultsTest {

    @Test
    public void testClinicTestConstructor() {
        AppTestResults.ClinicTest test =
                new AppTestResults.ClinicTest("HIV", "32 Road", "Positive", "13/10/2025");

        assertEquals("HIV", test.testType);
        assertEquals("32 Road", test.address);
        assertEquals("Positive", test.result);
        assertEquals("13/10/2025", test.date);
    }

    @Test
    public void testLoadFromCsvWithMissingFile() {
        List<AppTestResults.ClinicTest> tests =
                AppTestResults.loadFromCsv("file_that_does_not_exist.csv");

        assertNotNull(tests);
        assertTrue(tests.isEmpty());
    }
}