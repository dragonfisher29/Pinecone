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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import javafx.stage.Stage;

/**
 * Registration screen for new user signup
 */
public class RegistrationUI extends Application {
    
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
        primaryStage.setTitle("Pinecone - Register");
        
        Scene scene = new Scene(createRegisterView(), 450, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private VBox createRegisterView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: " + Appearance.BACKGROUND_HEX + ";");
        
        // Logo/Title
        Label titleLabel = new Label("Pinecone");
        titleLabel.setFont(Appearance.boldFont(36));
        titleLabel.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        
        Label subtitleLabel = new Label("Sexual Health Platform");
        subtitleLabel.setFont(Appearance.font(14));
        subtitleLabel.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        
        VBox titleBox = new VBox(5, titleLabel, subtitleLabel);
        titleBox.setAlignment(Pos.CENTER);
        
        // Registration form container
        VBox formContainer = new VBox(15);
        formContainer.setPadding(new Insets(30, 40, 30, 40));
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        formContainer.setMaxWidth(370);
        
        // Form title
        Label formTitle = new Label("Create Account");
        formTitle.setFont(Appearance.boldFont(24));
        formTitle.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        
        // First Name field
        Label firstNameLabel = new Label("First Name");
        firstNameLabel.setFont(Appearance.semiBoldFont(12));
        firstNameField = new TextField();
        firstNameField.setPromptText("Enter your first name");
        firstNameField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: " + Appearance.scaledSize(14) + ";");
        firstNameField.setPrefWidth(290);
        VBox firstNameBox = new VBox(5, firstNameLabel, firstNameField);
        
        // Last Name field
        Label lastNameLabel = new Label("Last Name");
        lastNameLabel.setFont(Appearance.semiBoldFont(12));
        lastNameField = new TextField();
        lastNameField.setPromptText("Enter your last name");
        lastNameField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: " + Appearance.scaledSize(14) + ";");
        lastNameField.setPrefWidth(290);
        VBox lastNameBox = new VBox(5, lastNameLabel, lastNameField);
        
        // Email field
        Label emailLabel = new Label("Email");
        emailLabel.setFont(Appearance.semiBoldFont(12));
        emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: " + Appearance.scaledSize(14) + ";");
        emailField.setPrefWidth(290);
        VBox emailBox = new VBox(5, emailLabel, emailField);
        
        // Phone field (optional)
        Label phoneLabel = new Label("Phone Number (optional)");
        phoneLabel.setFont(Appearance.semiBoldFont(12));
        phoneField = new TextField();
        phoneField.setPromptText("Enter your phone number");
        phoneField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: " + Appearance.scaledSize(14) + ";");
        phoneField.setPrefWidth(290);
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                phoneField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        VBox phoneBox = new VBox(5, phoneLabel, phoneField);
        
        // Password field
        Label passwordLabel = new Label("Password (minimum 8 characters)");
        passwordLabel.setFont(Appearance.semiBoldFont(12));
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: " + Appearance.scaledSize(14) + ";");
        passwordField.setPrefWidth(290);
        VBox passwordBox = new VBox(5, passwordLabel, passwordField);
        
        // Confirm Password field
        Label confirmPasswordLabel = new Label("Confirm Password");
        confirmPasswordLabel.setFont(Appearance.semiBoldFont(12));
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");
        confirmPasswordField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: " + Appearance.scaledSize(14) + ";");
        confirmPasswordField.setPrefWidth(290);
        VBox confirmPasswordBox = new VBox(5, confirmPasswordLabel, confirmPasswordField);
        
        // Error label
        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setFont(Appearance.font(12));
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setMaxWidth(290);
        
        // Register button
        registerButton = new Button("Create Account");
        registerButton.setStyle(Appearance.primaryButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(14) + "; -fx-padding: 12 20;");
        registerButton.setPrefWidth(290);
        registerButton.setOnAction(e -> handleRegistration());
        
        // Login link
        Hyperlink loginLink = new Hyperlink("Already have an account? Sign in here");
        loginLink.setFont(Appearance.font(12));
        loginLink.setOnAction(e -> openLoginScreen());
        
        // Add hover effect to button
        registerButton.setOnMouseEntered(e -> registerButton.setStyle(Appearance.accentButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(14) + "; -fx-padding: 12 20;"));
        registerButton.setOnMouseExited(e -> registerButton.setStyle(Appearance.primaryButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(14) + "; -fx-padding: 12 20;"));
        
        // Allow Enter key to submit
        confirmPasswordField.setOnAction(e -> handleRegistration());
        
        formContainer.getChildren().addAll(
            formTitle, 
            firstNameBox, 
            lastNameBox, 
            emailBox, 
            phoneBox, 
            passwordBox, 
            confirmPasswordBox, 
            errorLabel, 
            registerButton, 
            loginLink
        );
        
        // Wrap in ScrollPane for smaller screens
        ScrollPane scrollPane = new ScrollPane(formContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        root.getChildren().addAll(titleBox, scrollPane);
        
        return root;
    }
    
    private void handleRegistration() {
        // Clear previous error
        errorLabel.setVisible(false);
        
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validation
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
        
        // Disable button during registration
        registerButton.setDisable(true);
        registerButton.setText("Creating account...");
        
        // Perform registration in background thread
        new Thread(() -> {
            try {
                RegisterRequest request = new RegisterRequest(firstName, lastName, email, password, phone);
                AuthResponse response = authService.register(request);
                
                // Registration successful - switch to main app
                javafx.application.Platform.runLater(() -> {
                    openMainApplication(response);
                });
                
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
    }
    
    private void openLoginScreen() {
        LoginUI loginUI = new LoginUI();
        Stage loginStage = new Stage();
        loginUI.start(loginStage);
        primaryStage.close();
    }
    
    private void openMainApplication(AuthResponse authResponse) {
        // Create user object from auth response
        User user = new User(
            authResponse.getFirstName() + " " + authResponse.getLastName(),
            authResponse.getFirstName(),
            authResponse.getEmail(),
            "", // password not needed
            0,  // age - can be fetched separately if needed
            "", // gender
            ""  // orientation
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
