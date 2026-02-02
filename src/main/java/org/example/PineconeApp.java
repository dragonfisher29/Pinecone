package org.example;


// to run
// Open Maven tool window
// Plugins → javafx → javafx:run
// OR: Fix the normal Run config

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class PineconeApp extends Application {

    private Stage primaryStage;
    private static final double WINDOW_WIDTH = 375;
    private static final double WINDOW_HEIGHT = 812; // iPhone X height approx

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Pinecone");
        showRegistrationPage();
        stage.show();
    }

    private void showRegistrationPage() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white;");

        Label titleLabel = new Label("Create Account");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        
        Button registerButton = new Button("Sign Up");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-padding: 10;");

        // Skip button (Arrow)
        Button skipButton = new Button("Skip ->");
        skipButton.setStyle("-fx-background-color: transparent; -fx-text-fill: grey; -fx-font-size: 14;");
        skipButton.setOnAction(e -> showHomePage());

        root.getChildren().addAll(titleLabel, emailField, passwordField, registerButton, skipButton);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        primaryStage.setScene(scene);
    }

    private void showHomePage() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        // Top Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setSpacing(10);

        Label welcomeLabel = new Label("Welcome");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Notification Icon (Bell)
        Label notifIcon = new Label("\uD83D\uDD14"); // Bell emoji
        notifIcon.setFont(Font.font(24));

        // Settings Icon (Gear)
        Label settingsIcon = new Label("\u2699"); // Gear emoji
        settingsIcon.setFont(Font.font(24));

        header.getChildren().addAll(welcomeLabel, spacer, notifIcon, settingsIcon);
        root.setTop(header);

        // Main Content (Scrollable)
        VBox content = new VBox(25);
        content.setPadding(new Insets(0, 20, 20, 20));

        // 1. Advice Section
        HBox adviceSection = new HBox(15);
        adviceSection.setAlignment(Pos.CENTER_LEFT);
        
        // Placeholder image box
        StackPane imagePlaceholder = new StackPane();
        imagePlaceholder.setPrefSize(100, 100);
        imagePlaceholder.setStyle("-fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 10;");
        Circle circle = new Circle(10, Color.TRANSPARENT);
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(2);
        SVGPath mountain = new SVGPath();
        mountain.setContent("M 0 50 L 25 25 L 50 50 Z"); // Simple triangle
        mountain.setStroke(Color.BLACK);
        mountain.setFill(Color.TRANSPARENT);
        imagePlaceholder.getChildren().addAll(circle, mountain); // Very rough "image" icon
        
        VBox adviceText = new VBox(5);
        Label adviceTitle = new Label("Advice");
        adviceTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        Text adviceDesc = new Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie.");
        adviceDesc.setWrappingWidth(200);
        adviceDesc.setFont(Font.font("Arial", 12));
        
        adviceText.getChildren().addAll(adviceTitle, adviceDesc);
        adviceSection.getChildren().addAll(imagePlaceholder, adviceText);
        content.getChildren().add(adviceSection);

        // 2. Personalised Articles
        Label articlesTitle = new Label("Personalised Articles");
        articlesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        content.getChildren().add(articlesTitle);

        content.getChildren().add(createArticleItem("Article 1", "Short Read", "Lorem ipsum dolor sit amet, consectetur adipiscing elit."));
        content.getChildren().add(createArticleItem("Article 2", "Long Read", "Lorem ipsum dolor sit amet, consectetur adipiscing elit."));

        // 3. Search Bar
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(10));
        searchBar.setStyle("-fx-background-color: #F0F0F0; -fx-background-radius: 20;");
        
        Label hamburger = new Label("≡");
        hamburger.setFont(Font.font(20));
        
        TextField searchInput = new TextField();
        searchInput.setPromptText("Search information");
        searchInput.setStyle("-fx-background-color: transparent;");
        searchInput.setPrefWidth(200);
        
        Label searchIcon = new Label("🔍");
        
        searchBar.getChildren().addAll(hamburger, searchInput, searchIcon);
        content.getChildren().add(searchBar);

        // 4. Bookings and Results Link
        HBox bookingsLink = new HBox(10);
        bookingsLink.setAlignment(Pos.CENTER_LEFT);
        bookingsLink.setPadding(new Insets(10, 0, 10, 0));
        
        Label calendarIcon = new Label("📅");
        calendarIcon.setFont(Font.font(20));
        
        Label bookingsLabel = new Label("Bookings and Results");
        bookingsLabel.setFont(Font.font("Arial", 16));
        
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        
        Label arrowRight = new Label(">");
        
        bookingsLink.getChildren().addAll(calendarIcon, bookingsLabel, spacer2, arrowRight);
        content.getChildren().add(bookingsLink);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        primaryStage.setScene(scene);
    }

    private VBox createArticleItem(String title, String tag, String description) {
        VBox item = new VBox(5);
        item.setPadding(new Insets(10));
        item.setStyle("-fx-background-color: #FFF5F5; -fx-background-radius: 5;"); // Light pinkish bg

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Arial", 16));
        
        Label tagLbl = new Label(tag);
        tagLbl.setFont(Font.font("Arial", 10));
        tagLbl.setPadding(new Insets(2, 8, 2, 8));
        tagLbl.setStyle("-fx-border-color: grey; -fx-border-radius: 10; -fx-text-fill: grey;");
        
        header.getChildren().addAll(titleLbl, tagLbl);
        
        Text desc = new Text(description);
        desc.setWrappingWidth(300);
        desc.setFont(Font.font("Arial", 12));
        
        item.getChildren().addAll(header, desc);
        return item;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
