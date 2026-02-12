/*package test.org.example;

import org.example.AppTestResults;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

import static org.junit.Assert.*;

public class AppTestResultTest {
    @Test
    public void testClinicTestConstructorAndFields() {
        AppTestResults.ClinicTest t =
                new AppTestResults.ClinicTest("hiv", "32 patient road", "positive", "13/10/2025");

        assertEquals("hiv", t.testType);
        assertEquals("32 patient road", t.address);
        assertEquals("positive", t.result);
        assertEquals("13/10/2025", t.date);
    }

    @Test
    public void testLoadFromCsvLoadsOnlyNonWaitingTests() throws Exception {
        // temporary CSV file for the test
        File tmp = File.createTempFile("mockClinic", ".csv");
        tmp.deleteOnExit();

        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write("type,test type,address,result,date of result\n");
            fw.write("test,hiv,\"32, patient road\",waiting,waiting\n");
            fw.write("test,chlamydia,\"the house, the road\",positive,13/10/2025\n");
            fw.write("appointment,john doe,something,12/03/2026,14:00\n");
            fw.write("test,gonorrhea,Somewhere,negative,14/10/2025\n");
        }

        List<AppTestResults.ClinicTest> tests = AppTestResults.loadFromCsv(tmp.getAbsolutePath());

        assertNotNull(tests);
        assertEquals(2, tests.size());

        // check the loaded values
        AppTestResults.ClinicTest first = tests.get(0);
        assertEquals("chlamydia", first.testType);
        assertTrue(first.result.equalsIgnoreCase("positive"));
        assertEquals("13/10/2025", first.date);

        AppTestResults.ClinicTest second = tests.get(1);
        assertEquals("gonorrhea", second.testType);
        assertTrue(second.result.equalsIgnoreCase("negative"));
        assertEquals("14/10/2025", second.date);
    }

    @Test
    public void testLoadFromCsvMissingFileReturnsEmptyList() {
        List<AppTestResults.ClinicTest> tests = AppTestResults.loadFromCsv("this_file_does_not_exist_123.csv");
        assertNotNull(tests);
        assertTrue(tests.isEmpty());
    }
}
*/