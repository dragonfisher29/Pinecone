package org.example;

import org.example.client.AuthenticationService;
import org.example.dto.AuthResponse;
import org.example.dto.RegisterRequest;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import javafx.stage.Stage;

public class RegistrationUI extends Application {

    private static final String BG      = "#F7F7F4";
    private static final String TEXT    = "#111214";
    private static final String MUTED   = "#707789";
    private static final String GREEN   = "#1bb353";
    private static final String BORDER  = "#E8E8E5";
    private static final String RED     = "#E3342F";

    private final AuthenticationService authService;
    private Stage primaryStage;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;
    private TextField phoneField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private Label errorLabel;
    private Button registerButton;

    public RegistrationUI() {
        this.authService = new AuthenticationService();
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Pinecone");

        Scene scene = new Scene(createRegisterView(), 405, 800);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(405);
        primaryStage.setMinHeight(800);
        primaryStage.setMaxWidth(405);
        primaryStage.setMaxHeight(800);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private StackPane createRegisterView() {
        // ── heading ──────────────────────────────────────────────
        Label heading = new Label("Create account");
        heading.setFont(Appearance.boldFont(26));
        heading.setTextFill(Color.web(TEXT));

        Label subtitle = new Label("Your Sexual Health Platform");
        subtitle.setFont(Appearance.font(14));
        subtitle.setTextFill(Color.web(MUTED));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        VBox titleSection = new VBox(4, heading, subtitle);
        titleSection.setAlignment(Pos.CENTER);

        // ── fields ───────────────────────────────────────────────
        firstNameField = textField("Enter your first name");
        lastNameField  = textField("Enter your last name");
        emailField     = textField("Enter your email");
        phoneField     = textField("Enter your phone number (optional)");
        phoneField.textProperty().addListener((obs, old, nw) -> {
            if (!nw.matches("\\d*")) phoneField.setText(nw.replaceAll("[^\\d]", ""));
        });
        passwordField        = passField("Enter your password");
        confirmPasswordField = passField("Confirm your password");
        confirmPasswordField.setOnAction(e -> handleRegistration());

        // ── error ─────────────────────────────────────────────────
        errorLabel = new Label();
        errorLabel.setTextFill(Color.web(RED));
        errorLabel.setFont(Appearance.font(13));
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // ── primary button ────────────────────────────────────────
        registerButton = new Button("Create Account");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setMinHeight(50);
        registerButton.setStyle(btnStyle());
        registerButton.setOnAction(e -> handleRegistration());

        // ── link ──────────────────────────────────────────────────
        Hyperlink loginLink = new Hyperlink("Already have an account? Sign in");
        loginLink.setFont(Appearance.font(13));
        loginLink.setTextFill(Color.web(MUTED));
        loginLink.setBorder(null);
        loginLink.setOnAction(e -> openLoginScreen());

        // ── content ───────────────────────────────────────────────
        VBox content = new VBox(14,
                titleSection,
                fieldGroup(fieldLabel("First Name"),                    firstNameField),
                fieldGroup(fieldLabel("Last Name"),                     lastNameField),
                fieldGroup(fieldLabel("Email"),                         emailField),
                fieldGroup(fieldLabel("Phone Number (optional)"),       phoneField),
                fieldGroup(fieldLabel("Password (min. 8 characters)"),  passwordField),
                fieldGroup(fieldLabel("Confirm Password"),              confirmPasswordField),
                errorLabel,
                registerButton,
                loginLink);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(300);
        content.setPadding(new Insets(32, 0, 32, 0));

        // StackPane centers the fixed-width content inside the full-width scroll viewport
        StackPane scrollContent = new StackPane(content);
        scrollContent.setStyle("-fx-background-color: " + BG + ";");

        ScrollPane scroll = new ScrollPane(scrollContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background-color: " + BG + "; -fx-background: " + BG + ";");

        StackPane root = new StackPane(scroll);
        root.setStyle("-fx-background-color: " + BG + ";");
        return root;
    }

    // ── helpers ───────────────────────────────────────────────────

    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setFont(Appearance.semiBoldFont(13));
        l.setTextFill(Color.web(MUTED));
        return l;
    }

    private VBox fieldGroup(Label label, javafx.scene.control.Control field) {
        VBox box = new VBox(6, label, field);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private TextField textField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle(fieldStyle());
        f.setMaxWidth(Double.MAX_VALUE);
        return f;
    }

    private PasswordField passField(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        f.setStyle(fieldStyle());
        f.setMaxWidth(Double.MAX_VALUE);
        return f;
    }

    private String fieldStyle() {
        return "-fx-background-color: white;" +
               "-fx-border-color: " + BORDER + ";" +
               "-fx-border-width: 1.2;" +
               "-fx-background-radius: 14;" +
               "-fx-border-radius: 14;" +
               "-fx-padding: 12 16;" +
               "-fx-font-size: " + Appearance.scaledSize(15) + "px;" +
               "-fx-text-fill: " + TEXT + ";";
    }

    private String btnStyle() {
        return "-fx-background-color: " + GREEN + ";" +
               "-fx-text-fill: " + TEXT + ";" +
               "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 999;" +
               "-fx-cursor: hand;";
    }

    // ── logic (unchanged) ─────────────────────────────────────────

    private void handleRegistration() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        String firstName       = firstNameField.getText().trim();
        String lastName        = lastNameField.getText().trim();
        String email           = emailField.getText().trim();
        String phone           = phoneField.getText().trim();
        String password        = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all required fields");
            return;
        }
        if (!email.contains("@")) {
            showError("Please enter a valid email address");
            return;
        }
        if (password.length() < 8) {
            showError("Password must be at least 8 characters long");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match");
            return;
        }

        registerButton.setDisable(true);
        registerButton.setText("Creating account...");

        new Thread(() -> {
            try {
                RegisterRequest request = new RegisterRequest(firstName, lastName, email, password, phone);
                AuthResponse response = authService.register(request);
                javafx.application.Platform.runLater(() -> openMainApplication(response));
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showError(e.getMessage());
                    registerButton.setDisable(false);
                    registerButton.setText("Create Account");
                });
            }
        }).start();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void openLoginScreen() {
        LoginUI loginUI = new LoginUI();
        Stage loginStage = new Stage();
        loginUI.start(loginStage);
        primaryStage.close();
    }

    private void openMainApplication(AuthResponse authResponse) {
        User user = new User(
            authResponse.getFirstName() + " " + authResponse.getLastName(),
            authResponse.getFirstName(),
            authResponse.getEmail(),
            "", 0, "", ""
        );
        PineconeUI mainApp = new PineconeUI(user);
        Stage mainStage = new Stage();
        mainApp.start(mainStage);
        primaryStage.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
