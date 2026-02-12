package test.org.example;

import org.example.MessagesToClinic;
import org.junit.Test;
import org.junit.Assert;

public class MessagesToClinicTest {

    @Test
    public void getTestResultsTest() {
        List<String> result = getTestResults(3423);
        Assert.assertEquals({ "chlamydia positive 13/10/2025"}, result);
        List<String> noResutl = getTestResults(222);
        Assert.assertEquals({}, result);
    }

    @Test
    public void getTestWaitingTest(){
        List<String> result = getTestWaiting(332);
        Assert.assertEquals({"hiv waiting waiting",  "a waiting waiting"},result);
    }

    @Test
    public String setTestTest(){
        setTest(13, "hep c", "the address");
        List<String> result = getTestWaiting(13);
        Assert.assertEquals({"hep c waiting waiting"}, result);
    }

    @Test
    public String bookingsTest(){
        Assert.assertEquals({"15/02/2026 10:25", "15/02/2026 12:25"},getFreeAppointments());
        setBooking(11, "John", "Doe", "15/02/2026", "10:25");
        Assert.assertEquals({"15/02/2026 10:25"}, getBookedAppointments(11));
    }

}

