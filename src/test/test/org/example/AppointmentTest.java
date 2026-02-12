package test.test.org.example;

import org.example.Appointment;
import org.example.MessagesToClinic;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import java.time.LocalDateTime;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import static org.junit.Assert.*;

public class AppointmentTest {

    private static final String TEST_CSV_PATH = "testClinicAppointments.csv";

    /**
     * SETUP: Creates a test CSV file before each test
     * This ensures each test starts with a clean slate
     */
    @Before
    public void setUp() throws IOException {
        // Create test CSV file with sample data
        String csvContent = "patientId,booked,patient name,patient surname,date,time,extra\n" +
                "0,available,,,12/02/2026,09:00,N/A\n" +
                "0,available,,,12/02/2026,10:00,N/A\n" +
                "1,booked,john,doe,12/02/2026,11:00,N/A\n" +
                "0,available,,,13/02/2026,14:00,N/A\n";

        Files.write(Paths.get(TEST_CSV_PATH), csvContent.getBytes());
    }

    /**
     * CLEANUP: Deletes the test CSV file after each test
     * This keeps the test directory clean
     */
    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(Paths.get(TEST_CSV_PATH));
    }

    // ==================== APPOINTMENT CLASS TESTS ====================

    /**
     * Test: Constructor and Getters
     * Purpose: Verify that the Appointment object is created correctly
     *          and all getter methods return the expected values
     *
     * What it does:
     * 1. Creates an Appointment with specific values
     * 2. Calls each getter and asserts it returns the correct value
     */
    @Test
    public void testConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        Appointment appt = new Appointment(1, "Checkup", "General", "Clinic", now);

        // Assert each field matches what we set
        assertEquals(1, appt.getAppointmentId());
        assertEquals("Checkup", appt.getTitle());
        assertEquals("General", appt.getType());
        assertEquals("Clinic", appt.getLocation());
        assertEquals(now, appt.getDateTime());
    }

    /**
     * Test: Setters
     * Purpose: Verify that all setter methods work correctly
     *          and update the object's state
     *
     * What it does:
     * 1. Creates a new Appointment (with default values)
     * 2. Uses all setter methods to update the values
     * 3. Uses getters to verify the new values were set
     */
    @Test
    public void testSetters() {
        Appointment appt = new Appointment(1, "", "", "", LocalDateTime.now());
        LocalDateTime now = LocalDateTime.now();

        appt.setAppointmentId(2);
        appt.setTitle("Screening");
        appt.setType("Specific");
        appt.setLocation("Hospital");
        appt.setDateTime(now);

        assertEquals(2, appt.getAppointmentId());
        assertEquals("Screening", appt.getTitle());
        assertEquals("Specific", appt.getType());
        assertEquals("Hospital", appt.getLocation());
        assertEquals(now, appt.getDateTime());
    }

    // ==================== BOOKING SYSTEM TESTS ====================

    /**
     * Test: Successful Booking
     * Purpose: Verify that a booking succeeds when the appointment slot is available
     *
     * What it does:
     * 1. Calls setBooking with valid parameters for an available slot
     * 2. Asserts that the result is "appointment booked"
     */
    @Test
    public void testSuccessfulBooking() {
        String result = MessagesToClinic.setBooking(2, "Jane", "Smith", "12/02/2026", "09:00", TEST_CSV_PATH);
        assertEquals("appointment booked", result);
    }

    /**
     * Test: Booking Already Booked Slot
     * Purpose: Verify that booking fails when a slot is already taken
     *
     * What it does:
     * 1. Tries to book a slot that already has status "booked"
     * 2. Asserts that the result is "appointment not available"
     */
    @Test
    public void testBookingAlreadyBookedSlot() {
        String result = MessagesToClinic.setBooking(5, "Jane", "Smith", "12/02/2026", "11:00", TEST_CSV_PATH);
        assertEquals("appointment not available", result);
    }

    /**
     * Test: Booking Non-Existent Slot
     * Purpose: Verify that booking fails when the date/time slot doesn't exist in the CSV
     *
     * What it does:
     * 1. Tries to book a date/time that doesn't exist in our test CSV
     * 2. Asserts that the result is "appointment not available"
     */
    @Test
    public void testBookingNonExistentSlot() {
        String result = MessagesToClinic.setBooking(3, "Bob", "Johnson", "15/02/2026", "15:00", TEST_CSV_PATH);
        assertEquals("appointment not available", result);
    }

    /**
     * Test: CSV Data Persists After Booking
     * Purpose: Verify that the booking is actually written to the CSV file
     *          and persists for future reads
     *
     * What it does:
     * 1. Books an appointment
     * 2. Tries to book the same slot again (should fail since it's now booked)
     * 3. Asserts the second booking fails, proving data was persisted
     */
    @Test
    public void testDataPersistsAfterBooking() {
        // First booking should succeed
        String firstResult = MessagesToClinic.setBooking(2, "Jane", "Smith", "12/02/2026", "09:00", TEST_CSV_PATH);
        assertEquals("appointment booked", firstResult);

        // Second booking at same time should fail (already booked)
        String secondResult = MessagesToClinic.setBooking(3, "Bob", "Johnson", "12/02/2026", "09:00", TEST_CSV_PATH);
        assertEquals("appointment not available", secondResult);
    }

    /**
     * Test: Multiple Bookings on Different Slots
     * Purpose: Verify that we can book multiple different slots
     *
     * What it does:
     * 1. Books the first available slot
     * 2. Books the second available slot
     * 3. Asserts both bookings succeed
     */
    @Test
    public void testMultipleBookings() {
        String result1 = MessagesToClinic.setBooking(2, "Jane", "Smith", "12/02/2026", "09:00", TEST_CSV_PATH);
        String result2 = MessagesToClinic.setBooking(3, "Bob", "Johnson", "12/02/2026", "10:00", TEST_CSV_PATH);

        assertEquals("appointment booked", result1);
        assertEquals("appointment booked", result2);
    }

    /**
     * Test: Booking Format Validation
     * Purpose: Verify that the booking correctly matches date and time format
     *
     * What it does:
     * 1. Books using the exact date format expected (dd/MM/yyyy)
     * 2. Asserts it succeeds, showing the format matching works correctly
     */
    @Test
    public void testBookingFormatMatching() {
        // Using exact format: dd/MM/yyyy
        String result = MessagesToClinic.setBooking(2, "Jane", "Smith", "13/02/2026", "14:00", TEST_CSV_PATH);
        assertEquals("appointment booked", result);
    }

    /**
     * Test: Patient Information Stored
     * Purpose: Verify that patient's firstname and surname are correctly stored
     *
     * What it does:
     * 1. Books with specific patient details
     * 2. Reads the CSV file to verify the booking contains the correct patient info
     */
    @Test
    public void testPatientInformationStored() throws IOException {
        MessagesToClinic.setBooking(5, "TestFirst", "TestLast", "12/02/2026", "09:00", TEST_CSV_PATH);

        // Read the CSV file to verify the data was written
        String fileContent = new String(Files.readAllBytes(Paths.get(TEST_CSV_PATH)));

        // Assert that the booking contains our test patient's name
        assertTrue("Patient name should be in CSV", fileContent.contains("TestFirst"));
        assertTrue("Patient surname should be in CSV", fileContent.contains("TestLast"));
    }
}
