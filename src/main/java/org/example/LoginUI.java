package org.example;

import org.example.client.AuthenticationService;
import org.example.dto.AuthResponse;
import org.example.dto.LoginRequest;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import javafx.stage.Stage;

public class LoginUI extends Application {

    private static final String BG      = "#F7F7F4";
    private static final String TEXT    = "#111214";
    private static final String MUTED   = "#707789";
    private static final String GREEN   = "#1bb353";
    private static final String BORDER  = "#E8E8E5";
    private static final String RED     = "#E3342F";

    private final AuthenticationService authService;
    private Stage primaryStage;
    private TextField emailField;
    private PasswordField passwordField;
    private Label errorLabel;
    private Button loginButton;

    public LoginUI() {
        this.authService = new AuthenticationService();
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Pinecone");

        Scene scene = new Scene(createLoginView(), 405, 800);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(405);
        primaryStage.setMinHeight(800);
        primaryStage.setMaxWidth(405);
        primaryStage.setMaxHeight(800);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private StackPane createLoginView() {
        // ── heading ──────────────────────────────────────────────
        Label heading = new Label("Sign in");
        heading.setFont(Appearance.boldFont(26));
        heading.setTextFill(Color.web(TEXT));

        Label subtitle = new Label("Your Sexual Health Platform");
        subtitle.setFont(Appearance.font(14));
        subtitle.setTextFill(Color.web(MUTED));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        VBox titleSection = new VBox(4, heading, subtitle);
        titleSection.setAlignment(Pos.CENTER);

        // ── fields ───────────────────────────────────────────────
        Label emailLabel = fieldLabel("Email");
        emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setStyle(fieldStyle());
        emailField.setMaxWidth(Double.MAX_VALUE);

        Label passwordLabel = fieldLabel("Password");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(fieldStyle());
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setOnAction(e -> handleLogin());

        // ── error ─────────────────────────────────────────────────
        errorLabel = new Label();
        errorLabel.setTextFill(Color.web(RED));
        errorLabel.setFont(Appearance.font(13));
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // ── primary button ────────────────────────────────────────
        loginButton = new Button("Sign In");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setMinHeight(50);
        loginButton.setStyle(btnStyle());
        loginButton.setOnAction(e -> handleLogin());

        // ── link ──────────────────────────────────────────────────
        Hyperlink registerLink = new Hyperlink("Don't have an account? Register");
        registerLink.setFont(Appearance.font(13));
        registerLink.setTextFill(Color.web(MUTED));
        registerLink.setBorder(null);
        registerLink.setOnAction(e -> openRegisterScreen());

        // ── layout ────────────────────────────────────────────────
        VBox content = new VBox(16,
                titleSection,
                fieldGroup(emailLabel, emailField),
                fieldGroup(passwordLabel, passwordField),
                errorLabel,
                loginButton,
                registerLink);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(300);

        StackPane root = new StackPane(content);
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

    private void handleLogin() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }
        if (!email.contains("@")) {
            showError("Please enter a valid email address");
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("Signing in...");

        new Thread(() -> {
            try {
                LoginRequest request = new LoginRequest(email, password);
                AuthResponse response = authService.login(request);
                javafx.application.Platform.runLater(() -> openMainApplication(response));
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showError(e.getMessage());
                    loginButton.setDisable(false);
                    loginButton.setText("Sign In");
                });
            }
        }).start();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void openRegisterScreen() {
        RegistrationUI registrationUI = new RegistrationUI();
        Stage registerStage = new Stage();
        registrationUI.start(registerStage);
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
