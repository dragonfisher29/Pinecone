package org.example;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String name;
    private String username;
    private String email;
    private String password;
    private int age;
    private String sex;
    private String sexOrientation;
    List<TestResult> testResults;
    List<OrderTestKits> kitBookings;
    List<Appointment> appointments;
    

    public User(String name, String username, String email, String password, int age, String sex, String sexOrientation) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
        this.age = age;
        this.sex = sex;
        this.sexOrientation = sexOrientation;
        this.testResults = new ArrayList<>();
        this.kitBookings = new ArrayList<>();
        this.appointments = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public int getAge() {
        return age;
    }

    public String getSex() {
        return sex;
    }

    public String getSexOrientation() {
        return sexOrientation;
    }

    public boolean updateAge(int age) {
        if (age > 10 && age < 100) {
            this.age = age;
            return true;
        }
        return false;
    }

    public boolean updateSex(String sex) {
        if (sex != null && !sex.isEmpty()) {
            this.sex = sex;
            return true;
        }
        return false;
    }

    public boolean updateSexOrientation(String sexOrientation) {
        if (sexOrientation != null) {
            this.sexOrientation = sexOrientation;
            return true;
        }
        return false;
    }

    public String getEmail() {
        return email;
    }

    public String updatePassword(String password) {
        if (password != null && password.length() >= 8) {
            this.password = password;
            return "Password updated successfully";
        }
        return "Password must be at least 8 characters";
    }

    public String updateEmail(String email) {
        if (email != null && email.contains("@")) {
            this.email = email;
            return "Email updated successfully";
        }
        return "Invalid email format";
    }

    public boolean deleteAccount() {
        this.name = null;
        this.username = null;
        this.email = null;
        this.password = null;
        return true;
    }

    public boolean downloadData() {
        System.out.println("Downloading data for user: " + name);
        return true;
    }

    public boolean deleteData() {
        return true;
    }

    public void addTestResult(TestResult testResults) {
        this.testResults.add(testResults);
    }

    public List<TestResult> getTestResults() {
        return testResults;
    }

    public void addBookingTestKit(OrderTestKits booking) {
        this.kitBookings.add(booking);
    }

    public List<OrderTestKits> getBookingTestKits() {
        return kitBookings;
    }

    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}
