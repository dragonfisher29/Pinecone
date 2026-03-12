package org.example;

import com.opencsv.CSVReader;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;


public class AppTestResults {
    //storing the data
    public static class ClinicTest {
        public final String testType;
        public final String address;
        public final String result;
        public final String date;

        public ClinicTest(String testType, String address, String result, String date) {
            this.testType = testType;
            this.address = address;
            this.result = result;
            this.date = date;
        }
    }

    //link to mock clinic
    public static List<ClinicTest> loadFromCsv(String fileName) {
        List<ClinicTest> tests = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(fileName))) {
            String[] row;

            while ((row = reader.readNext()) != null) {
                if (row.length < 5) continue;

                String type = row[0].trim().toLowerCase();
                if (!type.equals("test")) continue;

                String testType = row[1].trim();
                String address = row[2].trim();
                String result = row[3].trim();
                String date = row[4].trim();

                if (result.equalsIgnoreCase("waiting")) continue;

                tests.add(new ClinicTest(testType, address, result, date));
            }
        } catch (Exception e) {
            return tests;
        }

        return tests; //return empty tests
    }

    //the ui for the window
    private final ClinicTest test;

    public AppTestResults(ClinicTest test) {
        this.test = test;
    }

    public Parent getView() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        Label title = new Label("Test Result: " + test.testType);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label address = new Label("Clinic Address: " + test.address);
        address.setTextFill(Color.GRAY);

        Label resultDate = new Label("Date of Result: " + test.date);
        resultDate.setTextFill(Color.GRAY);

        Label result = new Label("Result: " + test.result);
        result.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // colours for results
            //red = positive
            //green = negative
            //blue = waiting/pending etc
        String r = test.result.toLowerCase();

        if (r.contains("positive"))
            result.setTextFill(Color.RED);
        else if (r.contains("negative") || r.contains("normal"))
            result.setTextFill(Color.web(Appearance.ACCENT_HEX));
        else
            result.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        Label meaning = new Label("What this means:\nThis result was returned by the clinic.");
        Label nextSteps = new Label("What to do next:\nContact the clinic if you have questions.");
        Label contact = new Label("Contact:\nMock Clinic\n+44 01234 56789");

        layout.getChildren().addAll(
                title,
                new Separator(),
                address,
                resultDate,
                new Separator(),
                result,
                new Separator(),
                meaning,
                new Separator(),
                nextSteps,
                new Separator(),
                contact
        );

        return layout;
    }
}
