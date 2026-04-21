package org.example;

// to run: type in command line
// mvn clean compile exec:java "-Dexec.mainClass=org.example.PineconeApp"

import org.example.auth.TokenManager;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import javafx.stage.Stage;

/**
 * Main launcher for the Pinecone application.
 * Checks for existing valid JWT and auto-logs in if available,
 * otherwise starts with the login screen.
 */
public class PineconeApp extends Application {
    
    private final TokenManager tokenManager;
    
    public PineconeApp() {
        this.tokenManager = TokenManager.getInstance();
    }
    
    @Override
    public void start(Stage primaryStage) {
        // Check if user is already authenticated with a valid token
        if (tokenManager.isAuthenticated()) {
            // User has valid JWT, skip login and go to main app
            openMainApplication(primaryStage);
        } else {
            // No valid token, show welcome screen
            showWelcomeScreen(primaryStage);
        }
    }
    
    /**
     * Show the welcome screen with login and register options
     */
    private void showWelcomeScreen(Stage primaryStage) {
        primaryStage.setTitle("Pinecone - Welcome");
        
        VBox root = new VBox(30);
        root.setPadding(new Insets(60));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, " + Appearance.ACCENT_HEX + ", " + Appearance.PRIMARY_HEX + ");");
        
        // Logo/Title
        Label titleLabel = new Label("Welcome to Pinecone");
        titleLabel.setFont(Appearance.boldFont(42));
        titleLabel.setTextFill(Color.WHITE);
        
        Label subtitleLabel = new Label("Your Sexual Health Platform");
        subtitleLabel.setFont(Appearance.font(18));
        subtitleLabel.setTextFill(Color.web(Appearance.BACKGROUND_HEX));
        
        // Login button
        Button loginButton = new Button("Sign In");
        loginButton.setStyle("-fx-background-color: " + Appearance.BACKGROUND_HEX + "; -fx-text-fill: " + Appearance.PRIMARY_HEX + "; -fx-font-size: " + Appearance.scaledSize(16) + "; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 15 40;");
        loginButton.setPrefWidth(200);
        loginButton.setOnAction(e -> {
            LoginUI loginUI = new LoginUI();
            Stage loginStage = new Stage();
            loginUI.start(loginStage);
            primaryStage.close();
        });
        
        // Register button
        Button registerButton = new Button("Create Account");
        registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Appearance.BACKGROUND_HEX + "; -fx-font-size: " + Appearance.scaledSize(16) + "; -fx-font-weight: bold; -fx-border-color: " + Appearance.BACKGROUND_HEX + "; -fx-border-width: 2; -fx-border-radius: 25; -fx-background-radius: 25; -fx-padding: 15 40;");
        registerButton.setPrefWidth(200);
        registerButton.setOnAction(e -> {
            RegistrationUI registrationUI = new RegistrationUI();
            Stage registerStage = new Stage();
            registrationUI.start(registerStage);
            primaryStage.close();
        });
        
        // Hover effects
        loginButton.setOnMouseEntered(e -> loginButton.setStyle("-fx-background-color: rgba(224,251,252,0.92); -fx-text-fill: " + Appearance.PRIMARY_HEX + "; -fx-font-size: " + Appearance.scaledSize(16) + "; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 15 40;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("-fx-background-color: " + Appearance.BACKGROUND_HEX + "; -fx-text-fill: " + Appearance.PRIMARY_HEX + "; -fx-font-size: " + Appearance.scaledSize(16) + "; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 15 40;"));
        
        registerButton.setOnMouseEntered(e -> registerButton.setStyle("-fx-background-color: rgba(224,251,252,0.10); -fx-text-fill: " + Appearance.BACKGROUND_HEX + "; -fx-font-size: " + Appearance.scaledSize(16) + "; -fx-font-weight: bold; -fx-border-color: " + Appearance.BACKGROUND_HEX + "; -fx-border-width: 2; -fx-border-radius: 25; -fx-background-radius: 25; -fx-padding: 15 40;"));
        registerButton.setOnMouseExited(e -> registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Appearance.BACKGROUND_HEX + "; -fx-font-size: " + Appearance.scaledSize(16) + "; -fx-font-weight: bold; -fx-border-color: " + Appearance.BACKGROUND_HEX + "; -fx-border-width: 2; -fx-border-radius: 25; -fx-background-radius: 25; -fx-padding: 15 40;"));
        
        VBox buttonBox = new VBox(15, loginButton, registerButton);
        buttonBox.setAlignment(Pos.CENTER);
        
        root.getChildren().addAll(titleLabel, subtitleLabel, buttonBox);
        
        Scene scene = new Scene(root, 500, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    /**
     * Open the main application (skipping login)
     */
    private void openMainApplication(Stage primaryStage) {
        // Create user object from saved token data
        User user = new User(
            tokenManager.getUserFullName(),
            tokenManager.getUserFirstName(),
            tokenManager.getUserEmail(),
            "", // password not needed
            0,  // age - can be fetched separately if needed
            "", // gender
            ""  // orientation
        );
        
        PineconeUI mainApp = new PineconeUI(user);
        mainApp.start(primaryStage);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
