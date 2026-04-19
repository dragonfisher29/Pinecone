package org.example;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

public class MessagesToClinic{
    //getTestResults takes the patient id and optional file name. returns test type, result, date of result
    //getTestWaiting takes the patient id and optional file name. returns test type, "waiting, waiting"
    //getBookedAppointments takes the patient id and optional file name. returns dates and times
    //getFreeAppointments takes optional file name. returns dates and times.

    //setTest takes patient id, test type, address to deliver to. writes this to the csv
    //setBooking takes patientid, first name, surname, date, time. writes this to csv if the appointment exists and isnt already booked

    public static void main(String[] args) throws IOException {
        System.out.println(getFreeAppointments());
    }


    public static List<String> getTestResults(int patientId, String... fileNames){
        try {
            String fileName;
            if (fileNames.length == 0){
                fileName = ("mockClinicTests.csv");
            }
            else {fileName = fileNames[0];}

            CSVReader csvReader = new CSVReader(new FileReader(fileName));
            csvReader.skip(1);
            List<String> results = new ArrayList<>();

            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null){
                if (patientId == Integer.parseInt(nextLine[0]) && !nextLine[3].equals("waiting ")){
                    results.add(nextLine[1]+nextLine[3]+nextLine[4]);
            } }
            return results;
        }
        catch(Exception e){
            List<String> errorMsg = new ArrayList<>();
            errorMsg.add("tests not found: " + e);
            return errorMsg;
        }
    }

    //same as getTestResults but returns the ones that dont have results
    public static List<String> getTestWaiting(int patientId, String... fileNames){
        try {
            String fileName;
            if (fileNames.length == 0){
                fileName = ("mockClinicTests.csv");
            }
            else {fileName = fileNames[0];}

            CSVReader csvReader = new CSVReader(new FileReader(fileName));
            csvReader.skip(1);
            List<String> results = new ArrayList<>();

            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null){
                if (patientId == Integer.parseInt(nextLine[0]) && nextLine[3].equals("waiting ")){
                    results.add(nextLine[1]+nextLine[3]+nextLine[4]);
                } }
            return results;
        }
        catch(Exception e){
            List<String> errorMsg = new ArrayList<>();
            errorMsg.add("tests not found: " + e);
            return errorMsg;
        }
    }

    public static String setTest(int patientId, String testType, String address, String... fileNames){
        try {
            String fileName;
            if (fileNames.length == 0){
                fileName = ("mockClinicTests.csv");
            }
            else {fileName = fileNames[0];}

            CSVWriter csvWriter = new CSVWriter(new FileWriter(fileName, true));
            String[] newLine = {Integer.toString(patientId), testType , "'" + address + "'","waiting ","waiting"};
            csvWriter.writeNext(newLine);
            csvWriter.close();
            String output = "test booked";
            return (output);
        }

        catch (Exception e){
            String error =  "clinic not found: " + e;
            return error;}
    }

    public static String setBooking(int patientId, String title, String location, String date, String time, String... fileNames){
        if (fileNames.length > 0) {
            String fileName = fileNames[0];
            try {
                List<String[]> allRows = new ArrayList<>();
                CSVReader reader = new CSVReader(new FileReader(fileName));
                String[] row;
                boolean found = false;
                boolean success = false;
                
                while ((row = reader.readNext()) != null) {
                    // Check if row is valid data (skip header if checking content, but we need to write it back)
                    if (row.length >= 6 && row[4].equals(date) && row[5].equals(time)) {
                        found = true;
                        if (row[0].equals("0")) {
                            // Available slot
                            row[0] = String.valueOf(patientId);
                            row[1] = "booked";
                            row[2] = title;
                            row[3] = location;
                            success = true;
                        } else {
                            // Already booked
                            reader.close();
                            return "appointment not available";
                        }
                    }
                    allRows.add(row);
                }
                reader.close();
                
                if (success) {
                    CSVWriter writer = new CSVWriter(new FileWriter(fileName));
                    writer.writeAll(allRows);
                    writer.close();
                    return "appointment booked";
                } else {
                    return "appointment not available";
                }
            } catch (Exception e) {
                return "booking failed: " + e;
            }
        }

        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalDate localDate = LocalDate.parse(date, dateFormatter);
            LocalTime localTime = LocalTime.parse(time, timeFormatter);
            LocalDateTime dateTime = LocalDateTime.of(localDate, localTime);

            Map<String, Object> body = new HashMap<>();
            body.put("appointmentDate", dateTime);
            body.put("reason", title);
            body.put("notes", location);

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String json = mapper.writeValueAsString(body);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(Config.BACKEND_URL + "/api/appointments/user/" + patientId))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                return "appointment booked";
            }
            if (response.statusCode() == 400) {
                String reason = response.headers()
                        .firstValue("X-Error-Reason")
                        .orElse("appointment not available");
                return reason;
            }
            return "booking failed: http " + response.statusCode();
        } catch (Exception e) {
            return "booking failed: " + e;
        }
    }


    public static List<String> getBookedAppointments (int patientId, String... fileNames){
        try {
            String fileName;
            if (fileNames.length == 0){
                fileName = ("mockClinicAppointments.csv");
            }
            else {fileName = fileNames[0];}

            CSVReader csvReader = new CSVReader(new FileReader(fileName));
            csvReader.skip(1);
            List<String> results = new ArrayList<>();

            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null){
                if (patientId == Integer.parseInt(nextLine[0])){
                    results.add(nextLine[4]+" "+nextLine[5]);
                } }
            return results;
        }
        catch(Exception e){
            List<String> errorMsg = new ArrayList<>();
            errorMsg.add("appointments not found: " + e);
            return errorMsg;
        }
    }

    public static List<String> getFreeAppointments (String... fileNames){
        try {
            String fileName;
            if (fileNames.length == 0){
                fileName = ("mockClinicAppointments.csv");
            }
            else {fileName = fileNames[0];}

            CSVReader csvReader = new CSVReader(new FileReader(fileName));
            csvReader.skip(1);
            List<String> results = new ArrayList<>();

            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null){
                if (nextLine[0].equals("0")){
                    results.add(nextLine[4]+" "+nextLine[5]);
                } }
            return results;
        }
        catch(Exception e){
            List<String> errorMsg = new ArrayList<>();
            errorMsg.add("appointments not found: " + e);
            return errorMsg;
        }
    }

}
