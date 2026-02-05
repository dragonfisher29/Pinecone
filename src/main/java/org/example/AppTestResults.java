package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


public class AppTestResults extends Application {
    public void showConsolePreview() {
        System.out.println("Blood Test – Cholesterol");
        System.out.println("--------------------------------");
        System.out.println("Date Taken: 27 Jan 2026");
        System.out.println("Result Date: 31 Jan 2026");
        System.out.println("--------------------------------");
        System.out.println("Result: Normal");
        System.out.println("--------------------------------");
        System.out.println("What this means:");
        System.out.println("Your cholesterol levels are within the healthy range.");
        System.out.println("--------------------------------");
        System.out.println("What to do next:");
        System.out.println("No action needed at this time.");
        System.out.println("--------------------------------");
        System.out.println("Contact:");
        System.out.println("Mock Clinic");
        System.out.println("+44 01234 56789");
    }

    private Stage primaryStage;


    public void show(Stage stage) {
        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20;");
        Label title = new Label("Blood Test – Cholesterol");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        Label dateTaken = new Label("Date Taken: 27 Jan 2026");
        Label resultDate = new Label("Result Date: 31 Jan 2026");

        Label result = new Label("Result: Normal");

        Label meaning = new Label(
                "What this means:\n" +
                        "Your cholesterol levels are within the healthy range."
        );

        Label nextSteps = new Label(
                "What to do next:\n" +
                        "No action needed at this time."
        );

        Label contact = new Label(
                "Contact:\n" +
                        "Mock Clinic\n+44 01234 56789"
        );

        layout.getChildren().addAll(
                title,
                new Separator(),
                dateTaken,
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

        Scene scene = new Scene(layout, 400, 500);
        stage.setScene(scene);
        stage.setTitle("Test Result Details");
        stage.show();
    }

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        show(primaryStage);

    }
}
