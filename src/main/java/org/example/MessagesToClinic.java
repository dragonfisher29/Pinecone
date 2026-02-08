package org.example;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import com.opencsv.*;

public class MessagesToClinic{

    public static void main(String[] args){
        System.out.print(getTestResults(332, "mockClinicTests.csv"));
    }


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

            List<String> results = new ArrayList<>();
            CSVReader csvReader = new CSVReader(new FileReader(fileName).withSkipLines(1).build);

            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null && patientId == Integer.parseInt(nextLine[0]) && !nextLine[3].equals("waiting")){
                results.add(nextLine[1] + nextLine[3] + nextLine[4]);
            }
            return results;
        }
        catch(Exception e){
            List<String> errorMsg = new ArrayList<>();
            errorMsg.add("tests not found: " + e);
            return errorMsg;
        }
    }


    public static void readLine(String file){
        try {
            FileReader filereader = new FileReader(file);
            CSVReader csvReader = new CSVReader(filereader);
            String[] nextRecord;

            // we are going to read data line by line
            while ((nextRecord = csvReader.readNext()) != null) {
                for (String cell : nextRecord) {
                    System.out.print(cell + "\t");
                }
                System.out.println();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

}