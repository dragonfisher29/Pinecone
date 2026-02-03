package org.example;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import com.opencsv.*;

public class MessagesToClinic{

    public static void main(String[] args){
        System.out.print(testsFromClinic("mockClinic.csv"));
    }

    public static List<String> testsFromClinic(String fileName){
        try {
            List<String> results = new ArrayList<>();
            FileReader fileReader = new FileReader(fileName);
            CSVReader csvReader = new CSVReader(fileReader);
            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null){
                if(nextLine[0].equals("test") && !nextLine[3].equals("waiting")){
                    results.add(String.format("%s: %s, %s", nextLine[1], nextLine[3], nextLine[4]));
                }
            }
            return results;
        }
        catch(Exception e){
            List<String> errorMsg = new ArrayList<>();
            errorMsg.add("tests not found");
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