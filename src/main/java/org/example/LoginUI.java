package org.example;

import org.example.client.AuthenticationService;
import org.example.dto.AuthResponse;
import org.example.dto.LoginRequest;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Login screen for user authentication
 */
public class LoginUI extends Application {
    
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
        primaryStage.setTitle("Pinecone - Login");
        
        Scene scene = new Scene(createLoginView(), 400, 550);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private VBox createLoginView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // Logo/Title
        Label titleLabel = new Label("Pinecone");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.web("#4CAF50"));
        
        Label subtitleLabel = new Label("Sexual Health Platform");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.web("#666666"));
        
        VBox titleBox = new VBox(5, titleLabel, subtitleLabel);
        titleBox.setAlignment(Pos.CENTER);
        
        // Login form container
        VBox formContainer = new VBox(15);
        formContainer.setPadding(new Insets(30, 40, 30, 40));
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        formContainer.setMaxWidth(350);
        
        // Form title
        Label formTitle = new Label("Sign In");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        formTitle.setTextFill(Color.web("#333333"));
        
        // Email field
        Label emailLabel = new Label("Email");
        emailLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: 14;");
        emailField.setPrefWidth(270);
        
        VBox emailBox = new VBox(5, emailLabel, emailField);
        
        // Password field
        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle("-fx-background-radius: 5; -fx-padding: 10; -fx-font-size: 14;");
        passwordField.setPrefWidth(270);
        
        VBox passwordBox = new VBox(5, passwordLabel, passwordField);
        
        // Error label
        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setFont(Font.font("Arial", 12));
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setMaxWidth(270);
        
        // Login button
        loginButton = new Button("Sign In");
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 12 20;");
        loginButton.setPrefWidth(270);
        loginButton.setOnAction(e -> handleLogin());
        
        // Register link
        Hyperlink registerLink = new Hyperlink("Don't have an account? Register here");
        registerLink.setFont(Font.font("Arial", 12));
        registerLink.setOnAction(e -> openRegisterScreen());
        
        // Add hover effect to button
        loginButton.setOnMouseEntered(e -> loginButton.setStyle("-fx-background-color: #45a049; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 12 20;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 12 20;"));
        
        // Allow Enter key to submit
        passwordField.setOnAction(e -> handleLogin());
        
        formContainer.getChildren().addAll(formTitle, emailBox, passwordBox, errorLabel, loginButton, registerLink);
        
        root.getChildren().addAll(titleBox, formContainer);
        
        return root;
    }
    
    private void handleLogin() {
        // Clear previous error
        errorLabel.setVisible(false);
        
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        
        // Validation
        if (email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }
        
        if (!email.contains("@")) {
            showError("Please enter a valid email address");
            return;
        }
        
        // Disable button during login
        loginButton.setDisable(true);
        loginButton.setText("Signing in...");
        
        // Perform login in background thread
        new Thread(() -> {
            try {
                LoginRequest request = new LoginRequest(email, password);
                AuthResponse response = authService.login(request);
                
                // Login successful - switch to main app
                javafx.application.Platform.runLater(() -> {
                    openMainApplication(response);
                });
                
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
    }
    
    private void openRegisterScreen() {
        RegistrationUI registrationUI = new RegistrationUI();
        Stage registerStage = new Stage();
        registrationUI.start(registerStage);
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
