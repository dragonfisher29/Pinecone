package test.org.example;

import java.util.Arrays;
import java.util.List;

import org.example.MessagesToClinic;
import org.junit.Assert;
import org.junit.Test;

public class MessagesToClinicTest {

    @Test
    public void getTestResultsTest() {
        List<String> result = MessagesToClinic.getTestResults(3423);
        Assert.assertEquals(Arrays.asList(" chlamydia positive 13/10/2025"), result);
        List<String> noResult = MessagesToClinic.getTestResults(222);
        Assert.assertEquals(Arrays.asList(), noResult);
    }

    @Test
    public void getTestWaitingTest(){
        List<String> result = MessagesToClinic.getTestWaiting(332);
        Assert.assertEquals(Arrays.asList(" hiv waiting waiting", " a waiting waiting"), result);
    }

    @Test
    public void setTestTest(){
        String testFile = "test_clinic_tests.csv";
        // Clean up and create test file
        try {
            new java.io.File(testFile).delete();
            java.nio.file.Files.copy(
                java.nio.file.Paths.get("mockClinicTests.csv"),
                java.nio.file.Paths.get(testFile),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        } catch (Exception e) {
            // Ignore
        }
        
        MessagesToClinic.setTest(999, "hep c", "the address", testFile);
        List<String> result = MessagesToClinic.getTestWaiting(999, testFile);
        Assert.assertEquals(Arrays.asList("hep cwaiting waiting"), result);
        
        // Clean up
        new java.io.File(testFile).delete();
    }

    @Test
    public void bookingsTest(){
        // Check what's actually available in the CSV
        Assert.assertEquals(Arrays.asList("15/02/2026 12:25"), MessagesToClinic.getFreeAppointments());
        
        String testFile = "test_clinic_appointments.csv";
        // Clean up and create test file
        try {
            new java.io.File(testFile).delete();
            java.nio.file.Files.copy(
                java.nio.file.Paths.get("mockClinicAppointments.csv"),
                java.nio.file.Paths.get(testFile),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        } catch (Exception e) {
            // Ignore
        }
        
        MessagesToClinic.setBooking(11, "John", "Doe", "15/02/2026", "12:25", testFile);
        Assert.assertEquals(Arrays.asList("15/02/2026 12:25"), MessagesToClinic.getBookedAppointments(11, testFile));
        
        // Clean up
        new java.io.File(testFile).delete();
    }

}

