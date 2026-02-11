package test.org.example;

import org.example.Appointment;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;

public class AppointmentTest {

    @Test
    public void testConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        Appointment appt = new Appointment(1, "Checkup", "General", "Clinic", now);

        assertEquals(1, appt.getAppointmentId());
        assertEquals("Checkup", appt.getTitle());
        assertEquals("General", appt.getType());
        assertEquals("Clinic", appt.getLocation());
        assertEquals(now, appt.getDateTime());
    }

    @Test
    public void testSetters() {
        Appointment appt = new Appointment();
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
}
