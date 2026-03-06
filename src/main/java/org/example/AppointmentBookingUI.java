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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.util.StringConverter;
import java.util.function.Consumer;
import java.util.List;

import org.example.auth.TokenManager;
import org.example.client.BaseHttpClient;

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

        Label firstNameLabel = new Label("First Name:");
        TextField firstNameInput = new TextField();
        firstNameInput.setPromptText("Enter your first name");

        Label lastNameLabel = new Label("Last Name:");
        TextField lastNameInput = new TextField();
        lastNameInput.setPromptText("Enter your last name");

        Label titleLabel = new Label("Reason for appointment:");
        TextField titleInput = new TextField();
        titleInput.setPromptText("");

        Label locationLabel = new Label("Location:");
        ComboBox<String> locationCombo = new ComboBox<>();
        locationCombo.setPrefWidth(200);

        try {
            ClinicHttpClient clinicClient = new ClinicHttpClient();
            List<BackendClinic> clinics = clinicClient.getClinics();
            if (clinics != null) {
                for (BackendClinic clinic : clinics) {
                    if (clinic.getName() != null && !clinic.getName().isBlank()) {
                        locationCombo.getItems().add(clinic.getName());
                    }
                }
            }
        } catch (Exception e) {
            locationCombo.getItems().addAll("Clinic A", "Clinic B", "Clinic C", "Clinic D");
        }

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

        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    return;
                }
                DayOfWeek dayOfWeek = item.getDayOfWeek();
                boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
                boolean past = item.isBefore(LocalDate.now());
                if (weekend || past) {
                    setDisable(true);
                }
            }
        });

        Label timeLabel = new Label("Time:");
        Spinner<Integer> hourSpinner = new Spinner<>(10, 15, 10);
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0, 15);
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
        formGrid.add(locationCombo, 1, 3);

        formGrid.add(dateLabel, 0, 4);
        formGrid.add(datePicker, 1, 4);

        formGrid.add(timeLabel, 0, 5);
        formGrid.add(timeBox, 1, 5);

        TokenManager tokenManager = TokenManager.getInstance();
        String storedFirstName = tokenManager.getUserFirstName();
        String storedLastName = tokenManager.getUserLastName();
        if (storedFirstName != null && !storedFirstName.isEmpty()) {
            firstNameInput.setText(storedFirstName);
        }
        if (storedLastName != null && !storedLastName.isEmpty()) {
            lastNameInput.setText(storedLastName);
        }
        if (!locationCombo.getItems().isEmpty()) {
            locationCombo.getSelectionModel().selectFirst();
        }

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
                   titleInput.getText().isEmpty() || locationCombo.getValue() == null ||
                   datePicker.getValue() == null) {
                    statusLabel.setText("Please fill in all fields");
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;"); // Red
                    return;
                }

                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
                LocalDateTime dateTime = LocalDateTime.of(date, time);

                if (dateTime.isBefore(LocalDateTime.now())) {
                    statusLabel.setText("You cannot book an appointment in the past.");
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;");
                    return;
                }

                // Format date as dd/MM/yyyy for CSV
                String formattedDate = dateFormatter.format(date);

                // Format time as HH:mm for CSV
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                String formattedTime = time.format(timeFormatter);

                Long userId = tokenManager.getUserId();
                if (userId == null) {
                    statusLabel.setText("You must sign in before booking an appointment.");
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;");
                    return;
                }

                org.example.client.AppointmentClient client = new org.example.client.AppointmentClient();
                try {
                    client.createAppointment(userId, dateTime, titleInput.getText(), locationCombo.getValue());
                } catch (Exception ex) {
                    String message = ex.getMessage();
                    if (ex instanceof IllegalArgumentException && message != null && !message.isBlank()) {
                        statusLabel.setText(message);
                    } else {
                        statusLabel.setText("Booking failed. Please check your connection or try again.");
                    }
                    statusLabel.setStyle("-fx-text-fill: #d32f2f;");
                    return;
                }

                if (onAppointmentBooked != null) {
                    Appointment newAppt = new Appointment(
                            1,
                            titleInput.getText(),
                            "",
                            locationCombo.getValue(),
                            dateTime
                    );
                    onAppointmentBooked.accept(newAppt);
                }
                statusLabel.setText("Success! Appointment booked for " + firstNameInput.getText());
                statusLabel.setStyle("-fx-text-fill: #2e7d32;");
                firstNameInput.clear();
                lastNameInput.clear();
                titleInput.clear();
                datePicker.setValue(LocalDate.now());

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

    private static class BackendClinic {
        private Long id;
        private String name;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    private static class ClinicHttpClient extends BaseHttpClient {
        ClinicHttpClient() {
            super();
        }

        List<BackendClinic> getClinics() throws Exception {
            return getList("/api/clinics", BackendClinic.class);
        }
    }
}
