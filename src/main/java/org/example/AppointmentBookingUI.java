package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class AppointmentBookingUI extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Main Layout Container
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: #f4f4f4;"); // Light grey background

        // 2. Header
        Label headerLabel = new Label("Book New Appointment");
        headerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        headerLabel.setStyle("-fx-text-fill: #333333;");

        // 3. Form Grid
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        formGrid.setAlignment(Pos.CENTER);

        // --- Form Fields ---

        // Title
        Label titleLabel = new Label("Reason for appointment:");
        TextField titleInput = new TextField();
        titleInput.setPromptText("");

        // Location
        Label locationLabel = new Label("Location:");
        TextField locationInput = new TextField();
        locationInput.setPromptText("Choose location");
            // Needs to be a list of all locations for appointments

        // Date Picker
        Label dateLabel = new Label("Date:");
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());

        // Time Selection (Split into Hour/Minute for easier input)
        Label timeLabel = new Label("Time:");
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 9); // 0-23 hours, default 9
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0, 15); // 0-59 min, step 15
        hourSpinner.setPrefWidth(80);
        minuteSpinner.setPrefWidth(80);

        HBox timeBox = new HBox(10, hourSpinner, new Label(":"), minuteSpinner);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        // Add inputs to Grid (Column, Row)
        formGrid.add(titleLabel, 0, 0);
        formGrid.add(titleInput, 1, 0);

        formGrid.add(locationLabel, 0, 2);
        formGrid.add(locationInput, 1, 2);

        formGrid.add(dateLabel, 0, 3);
        formGrid.add(datePicker, 1, 3);

        formGrid.add(timeLabel, 0, 4);
        formGrid.add(timeBox, 1, 4);

        // 4. Action Area
        Button bookBtn = new Button("Book Appointment");
        bookBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        bookBtn.setPadding(new Insets(10, 20, 10, 20));

        Label statusLabel = new Label(""); // Feedback text
        statusLabel.setStyle("-fx-text-fill: #d32f2f;"); // Red for errors initially

        // 5. Button Logic
        bookBtn.setOnAction(e -> {
            try {
                // Validation
                if(titleInput.getText().isEmpty() || locationInput.getText().isEmpty() || datePicker.getValue() == null) {
                    statusLabel.setText("Please fill in all fields");
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;"); // Red
                    return;
                }

                // Construct LocalDateTime from UI components
                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
                LocalDateTime dateTime = LocalDateTime.of(date, time);

                // Create the object
                // Need to send this to the mock clinic
                Appointment newAppt = new Appointment(
                        1,
                        titleInput.getText(),
                        "",
                        locationInput.getText(),
                        dateTime
                );

                // Success Feedback
                statusLabel.setText("Success! Booked: " + newAppt.getTitle() + " on " + newAppt.getDateTime().toString());
                statusLabel.setStyle("-fx-text-fill: #2e7d32;"); // Green

                // Clear form
                 titleInput.clear();

            } catch (Exception ex) {
                statusLabel.setText("Error creating appointment.");
                ex.printStackTrace();
            }
        });

        // Add everything to main layout
        mainLayout.getChildren().addAll(headerLabel, formGrid, bookBtn, statusLabel);

        // 6. Stage Setup
        Scene scene = new Scene(mainLayout, 450, 500);
        primaryStage.setTitle("Book Appointment");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}