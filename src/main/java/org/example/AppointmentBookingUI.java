package org.example;

import java.io.InputStream;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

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

    private static final String BG_HEX = "#F7F7F4";
    private static final String TEXT_HEX = "#111214";
    private static final String MUTED_HEX = "#707789";
    private static final String GREEN_HEX = "#1bb353";
    private static final String BORDER_HEX = "#E8E8E5";

    public static Node createBookingForm(Consumer<Appointment> onAppointmentBooked) {
        VBox mainLayout = new VBox(22);
        mainLayout.setPadding(new Insets(8, 18, 24, 18));
        mainLayout.setAlignment(Pos.TOP_LEFT);
        mainLayout.setStyle("-fx-background-color: " + BG_HEX + ";");

        Label firstNameLabel = createFieldLabel("First name");
        TextField firstNameInput = new TextField();
        firstNameInput.setPromptText("Enter your first name");
        firstNameInput.setStyle(createInputStyle());
        firstNameInput.setPrefHeight(56);

        Label lastNameLabel = createFieldLabel("Last name");
        TextField lastNameInput = new TextField();
        lastNameInput.setPromptText("Enter your last name");
        lastNameInput.setStyle(createInputStyle());
        lastNameInput.setPrefHeight(56);

        Label titleLabel = createFieldLabel("Reason for appointment");
        TextField titleInput = new TextField();
        titleInput.setPromptText("e.g. Sexual health screening");
        titleInput.setStyle(createInputStyle());
        titleInput.setPrefHeight(56);

        Label locationLabel = createFieldLabel("Location");
        ComboBox<String> locationCombo = new ComboBox<>();
        locationCombo.setPrefWidth(200);
        locationCombo.setMaxWidth(Double.MAX_VALUE);
        locationCombo.setPrefHeight(56);
        locationCombo.setStyle(createInputStyle());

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

        Label dateLabel = createFieldLabel("Date");
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setPrefHeight(56);
        datePicker.setStyle(createInputStyle());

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

        Label timeLabel = createFieldLabel("Time");
        Spinner<Integer> hourSpinner = new Spinner<>(10, 15, 10);
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0, 15);
        styleSpinner(hourSpinner);
        styleSpinner(minuteSpinner);

        HBox timeBox = new HBox(10, hourSpinner, new Label(":"), minuteSpinner);
        timeBox.setAlignment(Pos.CENTER_LEFT);
        Label timeSeparator = (Label) timeBox.getChildren().get(1);
        timeSeparator.setStyle("-fx-text-fill: " + MUTED_HEX + "; -fx-font-size: " + Appearance.scaledSize(18) + "px;");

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

        VBox introCard = createSurfaceCard();
        introCard.getChildren().addAll(
                createSectionTitle("Book a clinic appointment"),
                createSectionBody("Choose a clinic, pick a date and time, and confirm your appointment in one place.")
        );

        VBox formCard = createSurfaceCard();
        formCard.getChildren().addAll(
                firstNameLabel, firstNameInput,
                lastNameLabel, lastNameInput,
                titleLabel, titleInput,
                locationLabel, locationCombo,
                dateLabel, datePicker,
                timeLabel, timeBox
        );

        Button bookBtn = new Button("Book Appointment");
        bookBtn.setStyle(createPrimaryButtonStyle());
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setMinHeight(58);

        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: " + Appearance.scaledSize(14) + "px;");
        statusLabel.setWrapText(true);

        bookBtn.setOnAction(e -> {
            try {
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

                String formattedDate = dateFormatter.format(date);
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
                statusLabel.setStyle("-fx-text-fill: " + GREEN_HEX + "; -fx-font-size: " + Appearance.scaledSize(14) + "px;");
                titleInput.clear();
                datePicker.setValue(LocalDate.now());

            } catch (Exception ex) {
                statusLabel.setText("Error creating appointment.");
                ex.printStackTrace();
            }
        });

        mainLayout.getChildren().addAll(introCard, formCard, bookBtn, statusLabel);

        return mainLayout;
    }

    public static Node createBookingForm() {
        return createBookingForm(appt -> {});
    }

    @Override
    public void start(Stage primaryStage) {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setSpacing(10);

        Button backBtn = createBackButton();

        Label titleLabel = new Label("Book Appointment");
        titleLabel.setFont(Appearance.boldFont(24));

        header.getChildren().addAll(backBtn, titleLabel);
        page.setTop(header);

        ScrollPane scrollPane = new ScrollPane(createBookingForm());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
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

    private static Button createBackButton() {
        Button btn = new Button();
        btn.setMinSize(40, 40);
        btn.setPrefSize(40, 40);
        btn.setMaxSize(40, 40);
        btn.setAlignment(Pos.CENTER);
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

        Node graphic = null;
        try (InputStream is = AppointmentBookingUI.class.getResourceAsStream("/icons/arrow.png")) {
            if (is != null) {
                ImageView iv = new ImageView(new Image(is));
                iv.setFitWidth(22);
                iv.setFitHeight(22);
                iv.setPreserveRatio(true);

                StackPane iconHolder = new StackPane(iv);
                iconHolder.setMinSize(22, 22);
                iconHolder.setPrefSize(22, 22);
                iconHolder.setMaxSize(22, 22);
                iconHolder.setAlignment(Pos.CENTER);
                graphic = iconHolder;
            }
        } catch (Exception e) {
            // Ignore
        }

        if (graphic == null) {
            Label arrow = new Label("←");
            arrow.setFont(Appearance.font(30));
            graphic = arrow;
        }

        btn.setGraphic(graphic);
        btn.setStyle(
                "-fx-background-color: #F7F7F5;" +
                "-fx-border-color: #E0E0DD;" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 999;" +
                "-fx-border-radius: 999;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 0;"
        );
        return btn;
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

    private static VBox createSurfaceCard() {
        VBox card = new VBox(16);
        card.setPadding(new Insets(28));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;"
        );
        return card;
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Appearance.boldFont(20));
        label.setStyle("-fx-text-fill: " + TEXT_HEX + ";");
        label.setWrapText(true);
        return label;
    }

    private static Label createSectionBody(String text) {
        Label label = new Label(text);
        label.setFont(Appearance.font(16));
        label.setStyle("-fx-text-fill: " + MUTED_HEX + ";");
        label.setWrapText(true);
        return label;
    }

    private static Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Appearance.font(17));
        label.setStyle("-fx-text-fill: " + MUTED_HEX + ";");
        return label;
    }

    private static String createInputStyle() {
        return "-fx-background-color: white;" +
                "-fx-border-color: " + BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-padding: 0 16 0 16;" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-text-fill: " + TEXT_HEX + ";";
    }

    private static void styleSpinner(Spinner<Integer> spinner) {
        spinner.setPrefWidth(90);
        spinner.setPrefHeight(56);
        spinner.setEditable(true);
        spinner.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: " + BORDER_HEX + ";" +
            "-fx-border-width: 1.2;" +
            "-fx-background-radius: 18;" +
            "-fx-border-radius: 18;"
        );
        spinner.getEditor().setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + TEXT_HEX + ";" +
            "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
            "-fx-padding: 0 2 0 12;"
        );
        HBox.setHgrow(spinner, Priority.NEVER);
    }

    private static String createPrimaryButtonStyle() {
        return "-fx-background-color: " + GREEN_HEX + ";" +
                "-fx-text-fill: " + TEXT_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 999;" +
                "-fx-cursor: hand;";
    }
}
