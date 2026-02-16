package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.util.StringConverter;
import java.util.function.Consumer;

public class AppointmentBookingUI extends Application {

    public static Node createBookingForm(Consumer<Appointment> onAppointmentBooked) {
        // 1. Main Layout Container
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle("-fx-background-color: white;");

        // 2. Header
        Label headerLabel = new Label("Book New Appointment");
        headerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        headerLabel.setStyle("-fx-text-fill: #333333;");

        // 3. Form Grid
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        formGrid.setAlignment(Pos.TOP_CENTER);

        // Form Fields

        // First Name
        Label firstNameLabel = new Label("First Name:");
        TextField firstNameInput = new TextField();
        firstNameInput.setPromptText("Enter your first name");

        // Last Name
        Label lastNameLabel = new Label("Last Name:");
        TextField lastNameInput = new TextField();
        lastNameInput.setPromptText("Enter your last name");

        // Title
        Label titleLabel = new Label("Reason for appointment:");
        TextField titleInput = new TextField();
        titleInput.setPromptText("");

        // Location
        Label locationLabel = new Label("Location:");
        TextField locationInput = new TextField();
        locationInput.setPromptText("Choose location");

        // Date Picker
        Label dateLabel = new Label("Date:");
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());

        // Set British date format (dd/MM/yyyy)
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        datePicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                if (date != null) {
                    return dateFormatter.format(date);
                }
                return "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string != null && !string.isEmpty()) {
                    return LocalDate.parse(string, dateFormatter);
                }
                return null;
            }
        });

        // Time Selection (Split into Hour/Minute for easier input)
        Label timeLabel = new Label("Time:");
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 9); // 0-23 hours, default 9
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0, 15); // 0-59 min, step 15
        hourSpinner.setPrefWidth(80);
        minuteSpinner.setPrefWidth(80);

        HBox timeBox = new HBox(10, hourSpinner, new Label(":"), minuteSpinner);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        // Add inputs to Grid (Column, Row)
        formGrid.add(firstNameLabel, 0, 0);
        formGrid.add(firstNameInput, 1, 0);

        formGrid.add(lastNameLabel, 0, 1);
        formGrid.add(lastNameInput, 1, 1);

        formGrid.add(titleLabel, 0, 2);
        formGrid.add(titleInput, 1, 2);

        formGrid.add(locationLabel, 0, 3);
        formGrid.add(locationInput, 1, 3);

        formGrid.add(dateLabel, 0, 4);
        formGrid.add(datePicker, 1, 4);

        formGrid.add(timeLabel, 0, 5);
        formGrid.add(timeBox, 1, 5);

        // 4. Action Area
        Button bookBtn = new Button("Book Appointment");
        bookBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        bookBtn.setPadding(new Insets(10, 20, 10, 20));
        bookBtn.setMaxWidth(Double.MAX_VALUE);

        Label statusLabel = new Label(""); // Feedback text
        statusLabel.setStyle("-fx-text-fill: #d32f2f;"); // Red for errors initially
        statusLabel.setWrapText(true);

        // 5. Button Logic
        bookBtn.setOnAction(e -> {
            try {
                // Validation
                if(firstNameInput.getText().isEmpty() || lastNameInput.getText().isEmpty() ||
                   titleInput.getText().isEmpty() || locationInput.getText().isEmpty() ||
                   datePicker.getValue() == null) {
                    statusLabel.setText("Please fill in all fields");
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;"); // Red
                    return;
                }

                // Construct LocalDateTime from UI components
                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
                LocalDateTime dateTime = LocalDateTime.of(date, time);

                // Format date as dd/MM/yyyy for CSV
                String formattedDate = dateFormatter.format(date);

                // Format time as HH:mm for CSV
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                String formattedTime = time.format(timeFormatter);

                String result = MessagesToClinic.setBooking(
                        1,
                        firstNameInput.getText(),
                        lastNameInput.getText(),
                        formattedDate,
                        formattedTime
                );

                if(result.equals("appointment booked")) {
                    if (onAppointmentBooked != null) {
                        Appointment newAppt = new Appointment(
                                1,
                                titleInput.getText(),
                                "",
                                locationInput.getText(),
                                dateTime
                        );
                        onAppointmentBooked.accept(newAppt);
                    }
                    statusLabel.setText("Success! Appointment booked for " + firstNameInput.getText());
                    statusLabel.setStyle("-fx-text-fill: #2e7d32;"); // Green
                    // Clear form
                    firstNameInput.clear();
                    lastNameInput.clear();
                    titleInput.clear();
                    locationInput.clear();
                    datePicker.setValue(LocalDate.now());
                } else {
                    // statusLabel.setText("Appointment not available");
                    statusLabel.setText(result);
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;"); // Red
                }

            } catch (Exception ex) {
                statusLabel.setText("Error creating appointment.");
                ex.printStackTrace();
            }
        });

        // Add everything to main layout
        mainLayout.getChildren().addAll(headerLabel, formGrid, bookBtn, statusLabel);

        return mainLayout;
    }

    public static Node createBookingForm() {
        return createBookingForm(appt -> {});
    }

    @Override
    public void start(Stage primaryStage) {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setSpacing(10);

        Button backBtn = new Button("←");
        backBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        backBtn.setFont(Font.font(24));

        Label titleLabel = new Label("Book Appointment");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        header.getChildren().addAll(backBtn, titleLabel);
        page.setTop(header);

        ScrollPane scrollPane = new ScrollPane(createBookingForm());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);

        // 6. Stage Setup
        Scene scene = new Scene(page, 450, 550);
        primaryStage.setTitle("Book Appointment");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
