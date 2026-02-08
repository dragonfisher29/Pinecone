package org.example;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

import com.opencsv.CSVReader;

public class MessagesToClinic{
    //getTestResults takes the patient id and optional file name. returns test type, result, date of result
    //getTestWaiting takes the patient id and optional file name. returns test type, "waiting, waiting"
    //getBookedAppointments takes the patient id and optional file name. returns dates and times
    //getFreeAppointments takes optional file name. returns dates and times.


    // takes patient id, and file name
    // if no file name is provided, uses "mockClinicTests.csv" by default
    // returns tests with results for patient id given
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