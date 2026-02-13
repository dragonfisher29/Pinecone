package org.example;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    public static String setBooking(int patientId, String firstname, String surname, String date, String time, String... fileNames){
        try{
            String fileName;
            if (fileNames.length == 0){
                fileName = ("mockClinicAppointments.csv");
            }
            else {fileName = fileNames[0];}

            CSVReader csvReader = new CSVReader(new FileReader(fileName));
            List<String[]> allRows = csvReader.readAll();
            csvReader.close();
            Boolean success = false;


            String[] newEntry = {Integer.toString(patientId), "booked", firstname, surname, date, time,""};
            List<String[]> writeRows = new ArrayList<>();
            for (int i = 0; i < allRows.size(); i++){
                // Skip header row
                if (i == 0) {
                    writeRows.add(allRows.get(i));
                    continue;
                }

                if (allRows.get(i)[4].equals(date) && allRows.get(i)[5].equals(time)){
                    if (allRows.get(i)[1].equals("booked")){
                        return "appointment not available";
                    }
                    else {
                        writeRows.add(newEntry);
                        success = true;
                    }
                }
                else{
                    writeRows.add(allRows.get(i));
                }
            }

            if (success) {
                CSVWriter csvWriter = new CSVWriter(new FileWriter(fileName), ',', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
                csvWriter.writeAll(writeRows);
                csvWriter.close();
                return "appointment booked";
            }
            else {return "appointment not available";}
        }

        catch(Exception e){
            return "booking failed: "+ e;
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