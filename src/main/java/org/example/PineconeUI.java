package org.example;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.*;

import org.example.auth.TokenManager;
import org.example.client.AppointmentClient;
import org.example.client.AuthenticationService;
import org.example.client.BaseHttpClient;
import org.example.client.HomeKitClient;
import org.example.dto.LoginRequest;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import static org.example.Search.articleContainsKeyword;

// to run: type in command line
// mvn clean compile exec:java "-Dexec.mainClass=org.example.PineconeUI"

public class PineconeUI extends Application {

    // keep a reference to the running UI so that other components can interact with it
    private static PineconeUI instance;

    private Stage primaryStage;
    private BorderPane rootLayout;
    private StackPane contentArea;
    
    private final User currentUser;
    private final List<Article> articles = new ArrayList<>();
    private final List<Notification> notifications = new ArrayList<>();
    private final AppointmentClient appointmentClient = new AppointmentClient();
    private final ResultHttpClient resultClient = new ResultHttpClient();
    private final TokenManager tokenManager = TokenManager.getInstance();
    
    // Page identifiers
    private static final String WELCOME_PAGE = "welcome";
    private static final String NOTIFICATIONS_PAGE = "notifications";
    private static final String SETTINGS_PAGE = "settings";
    private static final String PROFILE_PAGE = "profile";
    private static final String NOTIF_SETTINGS_PAGE = "notifSettings";
    private static final String BOOKINGS_AND_RESULTS_PAGE = "bookingsAndResults";
    private static final String BOOK_APPOINTMENT_PAGE = "bookAppointment";
    private static final String MY_APPOINTMENTS_PAGE = "myAppointments";
    private static final String TEST_RESULTS_PAGE = "testResults";
    private static final String ARTICLE_DETAIL_PAGE = "articleDetail";
    private static final String ALL_ARTICLES_PAGE = "allArticles";
    private static final String TEST_RESULT_DETAIL_PAGE = "testResultDetail";
    private static final String HOME_TEST_KIT_PAGE = "homeTestKit";
    private static final String HOME_KIT_HISTORY_PAGE = "homeKitHistory";
    private static final String MY_DATA_PAGE = "myData";
    private static final String APPEARANCE_PAGE = "appearance";
    private static final String SEARCH_PAGE = "search";
    
    private Article currentArticle;
    private TestResult currentTestResult;
    private BackendResult currentBackendResult;
    private AppTestResults.ClinicTest currentClinicTest;
    private static int notificationStyle = 0; // 0 is default, 1 is neutral, 2 is custom

    // Constructor for JavaFX (no-args required)
    public PineconeUI() {
        // Create sample user data
        this.currentUser = new User("John Doe", "JDoe", "jdoe@gmail.com", "12345678", 29, "Male", "Straight");
        
        // Add test results
        currentUser.addTestResult(new TestResult(1, "HIV", "available", LocalDate.of(2025, 9, 10)));
        currentUser.addTestResult(new TestResult(2, "Chlamydia", "available", LocalDate.of(2025, 9, 15)));
        currentUser.addTestResult(new TestResult(3, "Gonorrhea", "available", LocalDate.of(2025, 9, 20)));
        currentUser.addTestResult(new TestResult(4, "Syphilis", "available", LocalDate.of(2025, 10, 5)));
        currentUser.addTestResult(new TestResult(5, "Hepatitis B", "available", LocalDate.of(2025, 10, 12)));
        currentUser.addTestResult(new TestResult(6, "Hepatitis C", "available", LocalDate.of(2025, 11, 1)));

        // Add sample appointments
        currentUser.addAppointment(new Appointment(1, "General Checkup", "Checkup", "Main Clinic", LocalDateTime.now().plusDays(1).withHour(9).withMinute(0)));
        currentUser.addAppointment(new Appointment(2, "Sexual Health Screening", "Screening", "City Hospital", LocalDateTime.now().plusWeeks(1).withHour(14).withMinute(30)));
        
        initializeNotificationsFromAppointments();

        // Add sample notifications
        notifications.add(new Notification("Test Result Ready", "Your test result for Chlamydia is available.", "2 hours ago"));
        notifications.add(new Notification("Appointment Reminder", "You have an appointment tomorrow at 10:00 AM.", "Yesterday"));
        notifications.add(new Notification("New Article", "Check out the new article on sexual health.", "2 days ago"));
    }

    // Constructor for direct usage if needed (though Application.launch creates its own instance)

    //Static herlper for other classes to open an article
    public static void openArticle(Article article) {
        if (instance != null) {
            instance.currentArticle = article;
            instance.navigateTo(ARTICLE_DETAIL_PAGE);
        }
    }
    public PineconeUI(User user) {
        this.currentUser = user;
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // store instance for static access
        instance = this;
        this.primaryStage = stage;
        
        // Check if user is authenticated before showing the main app
        if (!tokenManager.isAuthenticated()) {
            // Not authenticated - redirect to login
            PineconeApp welcomeApp = new PineconeApp();
            welcomeApp.start(stage);
            return;
        }
        
        stage.setTitle("Pinecone App");
        
        initializeUI();
        
        Scene scene = new Scene(rootLayout, 375, 667);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(400);
        stage.setMinHeight(667);
        stage.setMaxWidth(400);
        stage.setMaxHeight(667);
        
        // Check if PIN is set and verify it BEFORE showing the stage
        PinManager pinManager = PinManager.getInstance();
        if (pinManager.isPinSet()) {
            // Show PIN verification before displaying the app
            if (showPinVerificationDialog()) {
                stage.show();
            }
        } else {
            stage.show();
        }
    }
    
    private boolean showPinVerificationDialog() {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("PIN Required");
        dialog.setHeaderText("Enter your 4-digit PIN");
        dialog.initOwner(primaryStage);
        
        // Make dialog match app size for full coverage
        dialog.setWidth(375);
        dialog.setHeight(667);
        dialog.setResizable(false);
        
        final boolean[] pinVerified = {false};
        
        // Prevent dialog from being closed without entering correct PIN
        dialog.setOnCloseRequest(event -> {
            if (!pinVerified[0]) {
                event.consume(); // Prevent closing only if PIN not verified
            }
        });
        
        // Create the PIN input field
        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setAlignment(Pos.CENTER);
        
        Label instructionLabel = new Label("Please enter your PIN to continue:");
        instructionLabel.setFont(Appearance.font(14));
        
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter PIN");
        pinField.setMaxWidth(200);
        pinField.setStyle("-fx-font-size: " + Appearance.scaledSize(24) + "px; -fx-alignment: center;");
        
        // Limit input to 4 digits
        pinField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d{0,4}")) {
                pinField.setText(oldValue);
            }
        });
        
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);
        
        // Show number of attempts
        final int[] attempts = {3};
        Label attemptsLabel = new Label("Attempts remaining: " + attempts[0]);
        attemptsLabel.setFont(Appearance.font(12));
        attemptsLabel.setTextFill(Color.GRAY);
        
        dialogContent.getChildren().addAll(instructionLabel, pinField, errorLabel, attemptsLabel);
        
        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK);
        
        // Handle OK button
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        
        okButton.setOnAction(event -> {
            String enteredPin = pinField.getText();
            PinManager pinManager = PinManager.getInstance();
            
            if (enteredPin.length() != 4) {
                errorLabel.setText("PIN must be 4 digits");
                errorLabel.setVisible(true);
                pinField.clear();
                event.consume(); // Prevent dialog from closing
            } else if (pinManager.verifyPin(enteredPin)) {
                // PIN is correct, allow dialog to close
                pinVerified[0] = true;
                // Don't consume event - let dialog close naturally
            } else {
                attempts[0]--;
                if (attempts[0] > 0) {
                    errorLabel.setText("Incorrect PIN. Try again.");
                    errorLabel.setVisible(true);
                    attemptsLabel.setText("Attempts remaining: " + attempts[0]);
                    pinField.clear();
                    event.consume(); // Prevent dialog from closing
                } else {
                    // Too many failed attempts - close the app
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Access Denied");
                    alert.setHeaderText("Too Many Failed Attempts");
                    alert.setContentText("The application will now close for security reasons.");
                    alert.showAndWait();
                    System.exit(0);
                }
            }
        });
        
        dialog.showAndWait();
        return pinVerified[0];
    }

    private void initializeUI() {
        rootLayout = new BorderPane();
        rootLayout.setStyle(Appearance.pageBackgroundStyle());
        
        contentArea = new StackPane();
        rootLayout.setCenter(contentArea);
        
        // Initial Page
        navigateTo(WELCOME_PAGE);
        
        // Bottom Navigation
        rootLayout.setBottom(createBottomNavigation());
    }


    // Navigation to another page
    private String currentPageId;
    // history stack of visited pages (excluding current)
    private final java.util.List<String> pageHistory = new java.util.ArrayList<>();


    // Makes it easier for other opages to use navigation by page ID
    public static void openPage(String pageId) {
        if (instance != null) {
            instance.navigateTo(pageId);
        }
    }

    public static void refreshCurrentPage() {
        if (instance != null && instance.currentPageId != null) {
            instance.navigateTo(instance.currentPageId, false);
        }
    }

    private void navigateTo(String pageId) {
        navigateTo(pageId, true);
    }

    private void navigateTo(String pageId, boolean pushHistory) {
        if (pushHistory && currentPageId != null && !currentPageId.equals(pageId)) {
            pageHistory.add(currentPageId);
        }
        currentPageId = pageId;

        Node page = null;
        switch (pageId) {
            case WELCOME_PAGE:
                page = createWelcomePage();
                break;
            case NOTIFICATIONS_PAGE:
                page = createNotificationsPage();
                break;
            case SETTINGS_PAGE:
                page = createSettingsPage();
                break;
            case PROFILE_PAGE:
                page = createProfilePage();
                break;
            case APPEARANCE_PAGE:
                page = AppearanceUI.createAppearancePage(() -> goBack());
                break;
            case NOTIF_SETTINGS_PAGE:
                page = createNotifSettingsPage();
                break;
            case BOOKINGS_AND_RESULTS_PAGE:
                page = createBookingsAndResultsPage();
                break;
            case BOOK_APPOINTMENT_PAGE:
                page = createBookAppointmentPage();
                break;
            case MY_APPOINTMENTS_PAGE:
                page = createMyAppointmentsPage();
                break;
            case TEST_RESULTS_PAGE:
                page = createTestResultsPage();
                break;
            case ARTICLE_DETAIL_PAGE:
                page = createArticleDetailPage();
                break;
            case ALL_ARTICLES_PAGE:
                page = createAllArticlesPage();
                break;
            case TEST_RESULT_DETAIL_PAGE:
                page = createTestResultDetailPage();
                break;
            case HOME_TEST_KIT_PAGE:
                page = createHomeTestKitPage();
                break;
            case HOME_KIT_HISTORY_PAGE:
                page = createHomeKitHistoryPage();
                break;
            case MY_DATA_PAGE:
                page = createMyDataPage();
                break;
            case SEARCH_PAGE:
                page = SearchUI.createSearchPage();
                break;
        }

        if (page != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(page);
        }
    }

    /**
     * Pop the last page from history and navigate there. Falls back to welcome.
     */
    private void goBack() {
        if (!pageHistory.isEmpty()) {
            String prev = pageHistory.remove(pageHistory.size() - 1);
            navigateTo(prev, false);
        } else {
            navigateTo(WELCOME_PAGE, false);
        }
    }

    // ==================== NOTIFICATIONS PAGE ====================
    private Node createNotificationsPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        
        HBox header = createHeader("Notifications", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);
        
        VBox list = new VBox();
        
        // Notifications from list
        for (int i = 0; i < notifications.size(); i++) {
            list.getChildren().add(createNotificationView(notifications.get(i)));
            if (i < notifications.size() - 1) {
                list.getChildren().add(createDivider());
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    private Node createNotificationView(Notification notification) {
        VBox item = new VBox(5);
        item.setPadding(new Insets(15));
        item.setStyle("-fx-cursor: hand;");
        
        // Light blue background for unread (using !isOpened as unread)
        if (!notification.getOpenStatus()) {
             item.setStyle(item.getStyle() + "-fx-background-color: rgba(119,150,109,0.18);");
        } else {
             item.setStyle(item.getStyle() + "-fx-background-color: white;");
        }
        
        item.setOnMouseClicked(e -> {
            if (!notification.getOpenStatus()) {
                notification.setOpened(true);
                navigateTo(NOTIFICATIONS_PAGE); // Refresh to show read status
            }
        });
        
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.setMaxWidth(Double.MAX_VALUE);
            
        if (!notification.getOpenStatus()) {
            Label dot = new Label("●");
            dot.setTextFill(Color.RED);
            dot.setFont(Appearance.font(12));
            topRow.getChildren().add(dot);
        }
        
        Label titleLabel = new Label(notification.displayTitle(notificationStyle));
        titleLabel.setFont(Appearance.boldFont(16));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label timeLabel = new Label(notification.getTime());
        timeLabel.setFont(Appearance.font(12));
        timeLabel.setTextFill(Color.GRAY);
        timeLabel.setMinWidth(Region.USE_PREF_SIZE);
        timeLabel.setMaxWidth(Region.USE_PREF_SIZE);
        
        topRow.getChildren().addAll(titleLabel, spacer, timeLabel);
        
        Label msgLabel = new Label(notification.displayContents(notificationStyle));
        msgLabel.setFont(Appearance.font(14));
        msgLabel.setWrapText(true);
        
        item.getChildren().addAll(topRow, msgLabel);
        return item;
    }

    // ==================== WELCOME PAGE ====================
    private Node createWelcomePage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setSpacing(10);
        
        Label welcomeLabel = new Label("Welcome");
        welcomeLabel.setFont(Appearance.boldFont(32));
        welcomeLabel.setWrapText(true);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button notifBtn = createIconButton("bell.png", "🔔", 24);
        notifBtn.setTooltip(new Tooltip("Notifications"));
        notifBtn.setOnAction(e -> navigateTo(NOTIFICATIONS_PAGE));

        Button profileBtn = createIconButton("profile.png", "👤", 24);
        profileBtn.setTooltip(new Tooltip("Profile"));
        profileBtn.setOnAction(e -> navigateTo(PROFILE_PAGE));

        header.getChildren().addAll(welcomeLabel, spacer, notifBtn, profileBtn);
        page.setTop(header);

        // Content
        VBox content = new VBox(20);
        content.setPadding(new Insets(10, 20, 20, 20));
        
        // Advice Section
        content.getChildren().add(createAdvicePanel());
        
        Label articlesTitle = new Label("Personalised Articles");
        articlesTitle.setFont(Appearance.boldFont(24));
        articlesTitle.setWrapText(true);

        Button viewAllBtn = new Button("View all");
        viewAllBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Appearance.PRIMARY_HEX + "; -fx-underline: true; -fx-cursor: hand; -fx-padding: 0;");
        viewAllBtn.setOnAction(e -> navigateTo(ALL_ARTICLES_PAGE));
        viewAllBtn.setMinWidth(Region.USE_PREF_SIZE);
        viewAllBtn.setMaxWidth(Region.USE_PREF_SIZE);

        Region articlesSpacer = new Region();
        HBox.setHgrow(articlesSpacer, Priority.ALWAYS);

        HBox articlesHeader = new HBox(10);
        articlesHeader.setAlignment(Pos.CENTER_LEFT);
        articlesHeader.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(articlesTitle, Priority.ALWAYS);
        articlesHeader.getChildren().addAll(articlesTitle, articlesSpacer, viewAllBtn);
        content.getChildren().add(articlesHeader);

        Label articlesInfo = new Label(getPersonalisedArticlesInfoText());
        articlesInfo.setWrapText(true);
        articlesInfo.setMaxWidth(Double.MAX_VALUE);
        articlesInfo.setPrefWidth(0);
        articlesInfo.setFont(Appearance.font(12));
        content.getChildren().add(articlesInfo);

        List<Article> personalisedArticles = getPersonalisedArticles();
        if (personalisedArticles.isEmpty()) {
            personalisedArticles = ArticleLibrary.getAllArticles();
        }

        int limit = Math.min(3, personalisedArticles.size());
        for (int i = 0; i < limit; i++) {
            content.getChildren().add(createArticleItem(personalisedArticles.get(i)));
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    private Node createAdvicePanel() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(10, 0, 10, 0));
        
        StackPane imagePlaceholder = new StackPane();
        imagePlaceholder.setPrefSize(100, 100);
        imagePlaceholder.setMinSize(100, 100);
        imagePlaceholder.setStyle("-fx-border-color: " + Appearance.PRIMARY_HEX + "; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-color: white;");
        InputStream iconStream = PineconeUI.class.getResourceAsStream("/images/SPOILER_1773330052238.png");
        if (iconStream != null) {
            ImageView iconView = new ImageView(new Image(iconStream));
            iconView.setPreserveRatio(true);
            iconView.setFitWidth(90);
            iconView.setFitHeight(90);
            imagePlaceholder.getChildren().add(iconView);
        } else {
            Label imgLabel = new Label("🖼");
            imgLabel.setFont(Appearance.font(40));
            imagePlaceholder.getChildren().add(imgLabel);
        }
        
        VBox textPanel = new VBox(5);
        Label title = new Label(currentUser.getName());
        title.setFont(Appearance.boldFont(20));
        title.setWrapText(true);
        
        Text desc = new Text(getPersonalisedAdviceText());
        desc.setWrappingWidth(200);
        desc.setFont(Appearance.font(12));
        
        textPanel.getChildren().addAll(title, desc);
        panel.getChildren().addAll(imagePlaceholder, textPanel);
        
        return panel;
    }

    private String getPersonalisedAdviceText() {
        int age = currentUser.getAge();
        String sex = normalize(currentUser.getSex());
        String orientation = normalize(currentUser.getSexOrientation());

        boolean hasAge = age > 0;
        boolean hasSex = sex != null && !sex.isEmpty();
        boolean hasOrientation = orientation != null && !orientation.isEmpty();

        String name = currentUser.getName();
        String greeting = (name != null && !name.isEmpty()) ? "Hi " + name + ", " : "";

        if (!hasAge && !hasSex && !hasOrientation) {
            return "Welcome to Pinecone. You can add your age, sex and sexual orientation in Profile whenever you are ready, and we will use them to tailor advice for you.";
        }

        if (hasAge && age < 25) {
            if (hasOrientation && (orientation.equals("gay") || orientation.equals("bisexual") || orientation.equals("queer"))) {
                return greeting + "regular STI testing and considering HIV PrEP can help you look after your sexual health.";
            }
            return greeting + "people under 25 are recommended to get regular STI tests if they are sexually active.";
        }

        if (hasSex && sex.equals("female")) {
            return greeting + "you can use this app to book check-ups, plan contraception reviews and get STI testing when you need it.";
        }

        if (hasSex && sex.equals("male")) {
            return greeting + "use Pinecone to stay on top of STI testing and get clear information about your results.";
        }

        return greeting + "your home screen shows articles and tools chosen to fit the details in your profile.";
    }

    private Node createArticleItem(Article article) {
        VBox panel = new VBox(5);
        panel.setPadding(new Insets(10));
        panel.setMaxWidth(Double.MAX_VALUE);
        panel.setStyle("-fx-background-color: white; -fx-cursor: hand; -fx-border-color: rgba(7,57,60,0.12); -fx-border-radius: 8; -fx-background-radius: 8;");
        panel.setOnMouseClicked(e -> {
            currentArticle = article;
            navigateTo(ARTICLE_DETAIL_PAGE);
        });

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(article.getTitle());
        title.setFont(Appearance.boldFont(16));
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);

        Label badge = new Label(getArticleWordCountLabel(article));
        badge.setFont(Appearance.font(10));
        badge.setPadding(new Insets(2, 6, 2, 6));
        badge.setStyle("-fx-border-color: grey; -fx-border-radius: 10; -fx-text-fill: grey;");
        badge.setMinWidth(Region.USE_PREF_SIZE);
        badge.setMaxWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(title, spacer, badge);

        Label desc = new Label(article.getShortDescription());
        desc.setFont(Appearance.font(12));
        desc.setWrapText(true);
        desc.setMaxWidth(Double.MAX_VALUE);
        desc.setPrefWidth(0);

        if (article.getImagePath() != null && !article.getImagePath().isBlank()) {
            ImageView thumb = loadArticleImage(article.getImagePath(), 90, 70);
            HBox row = new HBox(10);
            row.setAlignment(Pos.TOP_LEFT);
            VBox textCol = new VBox(5);
            HBox.setHgrow(textCol, Priority.ALWAYS);
            HBox.setHgrow(desc, Priority.ALWAYS);
            textCol.getChildren().addAll(header, desc);
            row.getChildren().addAll(thumb, textCol);
            panel.getChildren().add(row);
        } else {
            panel.getChildren().addAll(header, desc);
        }

        return panel;
    }

    private ImageView loadArticleImage(String imagePath, double width, double height) {
        ImageView iv = new ImageView();
        iv.setFitWidth(width);
        iv.setFitHeight(height);
        iv.setPreserveRatio(false);
        iv.setSmooth(true);
        try {
            Image img = new Image(Config.BACKEND_URL + imagePath, true);
            iv.setImage(img);
        } catch (Exception ignored) {
        }
        iv.setStyle("-fx-background-radius: 6;");
        if (width > 0 && height > 0) {
            Rectangle clip = new Rectangle(width, height);
            clip.setArcWidth(12);
            clip.setArcHeight(12);
            iv.setClip(clip);
        }
        return iv;
    }

    private String getArticleWordCountLabel(Article article) {
        String text = article.getFullContent();
        if (text == null || text.isBlank()) {
            text = article.getShortDescription();
        }
        if (text == null || text.isBlank()) {
            return "";
        }
        String[] words = text.trim().split("\\s+");
        int wordCount = words.length;
        return wordCount + " words";
    }

    // ==================== ARTICLE DETAIL PAGE ====================
    private Node createArticleDetailPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        
        page.setTop(createHeader("Article", true));
        
        if (currentArticle == null) return page;

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));
        content.setMaxWidth(Double.MAX_VALUE);

        // Banner image
        if (currentArticle.getImagePath() != null && !currentArticle.getImagePath().isBlank()) {
            Region banner = new Region();
            banner.setMinHeight(200);
            banner.setPrefHeight(200);
            banner.setMaxHeight(200);
            banner.setMaxWidth(Double.MAX_VALUE);
            banner.setStyle(
                "-fx-background-image: url('" + Config.BACKEND_URL + currentArticle.getImagePath() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;" +
                "-fx-background-radius: 10;"
            );
            content.getChildren().add(banner);
        }

        //Title
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.TOP_LEFT);
        titleRow.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(currentArticle.getTitle());
        title.setFont(Appearance.boldFont(30));
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(title, Priority.ALWAYS);

        Label badge = new Label(getArticleWordCountLabel(currentArticle));
        badge.setMinWidth(Region.USE_PREF_SIZE);
        badge.setMaxWidth(Region.USE_PREF_SIZE);
        badge.setStyle(
                "-fx-border-color: " + Appearance.ACCENT_HEX + ";" +
                        "-fx-border-radius: 999;" +
                        "-fx-background-radius: 999;" +
                        "-fx-padding: 4 12;" +
                        "-fx-text-fill: " + Appearance.PRIMARY_HEX + ";"
        );
        titleRow.getChildren().addAll(title, badge);

        //bibliography and date
        Label author = new Label("By " + currentArticle.getAuthor());
        author.setFont(Appearance.italicFont(14));
        author.setTextFill(Color.GRAY);
        
        Label date = new Label(currentArticle.getDate());
        date.setTextFill(Color.GRAY);

        //divider
        Separator sep = new Separator();

        //Article body
        Label body = new Label(currentArticle.getFullContent());
        body.setWrapText(true);
        body.setFont(Appearance.font(15));
        body.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        body.setMaxWidth(Double.MAX_VALUE);
        body.setPrefWidth(0);
        body.setTextOverrun(OverrunStyle.CLIP);
        body.setMinHeight(Region.USE_PREF_SIZE);
        body.setMaxHeight(Double.MAX_VALUE);

        content.getChildren().addAll(titleRow, author, date, sep, body);

        //scroll pane
        ScrollPane scrollPane = new ScrollPane(content);        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());

        page.setCenter(scrollPane);
        return page;
    }

    private Node createAllArticlesPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        HBox header = createHeader("Articles", true);
        Button searchBtn = createIconButton("search.png", "🔍", 24);
        searchBtn.setTooltip(new Tooltip("Search"));
        searchBtn.setOnAction(e -> navigateTo(SEARCH_PAGE));
        header.getChildren().add(searchBtn);
        page.setTop(header);

        VBox content = new VBox(12);
        content.setPadding(new Insets(10, 20, 20, 20));

        List<Article> all = ArticleLibrary.getAllArticles();
        all = orderPersonalisedArticles(all);
        for (Article a : all) {
            content.getChildren().add(createArticleItem(a));
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);

        return page;
    }

    private List<Article> getPersonalisedArticles() {
        List<Article> allArticles = ArticleLibrary.getAllArticles();
        List<Article> personalised = new ArrayList<>();
        for (Article article : allArticles) {
            if (articleMatchesCurrentUser(article)) {
                personalised.add(article);
            }

        }
        List<Article> orderedPersonalised = orderPersonalisedArticles(personalised);
        return orderedPersonalised;
    }

    private List<Article> orderPersonalisedArticles(List<Article> articles) {

        LinkedHashMap<Article, Integer> table = new LinkedHashMap<>();

        List<BackendResult> backendResults = null;
        Long userId = tokenManager.getUserId(); // what is tokenmanager
        if (userId != null) {
            try {
                backendResults = resultClient.getResultsForUser(userId);
            } catch (Exception e) {
                backendResults = null;
            }
        }
        List<BackendResult> relevantResults = new ArrayList<BackendResult>();
        if (backendResults != null) {
            backendResults.sort(Comparator.comparing(PineconeUI::backendResultLocalDate));
            LocalDate localDate = LocalDate.now();
            int currentYear = localDate.getYear();
            int currentMonth = localDate.getMonthValue();
            if (currentMonth < 6) {
                for (BackendResult result : backendResults) {
                    if (backendResultLocalDate(result).getYear() >= (currentYear - 1) && !result.getResult().equals("Negative")) {
                        relevantResults.add(result);
                    }
                }
            } else {
                for (BackendResult result : backendResults) {
                    if (backendResultLocalDate(result).getYear() == (currentYear) && !result.getResult().equals("Negative")) {
                        relevantResults.add(result);
                    }
                }
            }
        }


        for (Article article : articles) {
            table.put (article, personalisedPoints(article, relevantResults));
        }


        List<Map.Entry<Article, Integer> > list
                = new ArrayList<Map.Entry<Article, Integer> >(table.entrySet());

        Collections.sort(list, new Comparator<Map.Entry<Article, Integer> >() {
            public int compare(Map.Entry<Article, Integer> o1, Map.Entry<Article, Integer> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        });

        List<Article> result = new ArrayList<>();
        for (Map.Entry<Article, Integer> entry : list) {
            result.add(entry.getKey());
        }

        return result;
    }

    private Integer personalisedPoints(Article article, List<BackendResult> relevantResults) {
        int userAge = currentUser.getAge();

        int points = 0;

        Integer minAge = article.getMinAge();
        Integer maxAge = article.getMaxAge();
        String articleSex = normalize(article.getSex());
        String articleOrientation = normalize(article.getSexualOrientation());

        if (minAge != null && maxAge != null) {
            points++;
            if (userAge <= (maxAge - 5) && userAge >= (minAge + 5)) {
                points++;
            }
        }
        if (articleSex != null) {
            points++;
        }
        if (articleOrientation != null) {
            points++;
        }

        if (relevantResults != null) {

            for (BackendResult result : relevantResults) {
            if (!result.getReason().isEmpty()){

                if (articleContainsKeyword(article, result.getReason().toLowerCase())) {
                    points++;
                    points++;
            }}
        }}

        return points;
    }



    private String getPersonalisedArticlesInfoText() {
        int age = currentUser.getAge();
        String sexRaw = currentUser.getSex();
        String orientationRaw = currentUser.getSexOrientation();

        boolean hasAge = age > 0;
        boolean hasSex = sexRaw != null && !sexRaw.trim().isEmpty();
        boolean hasOrientation = orientationRaw != null && !orientationRaw.trim().isEmpty();

        if (!hasAge && !hasSex && !hasOrientation) {
            return "These articles come from our database and are written by health professionals. If you add your age, sex and sexual orientation in Profile, we can highlight content that is most relevant to you.";
        }

        return "These articles are loaded from our database and shown based on the details you have entered in your Profile.";
    }

    private boolean articleMatchesCurrentUser(Article article) {
        int userAge = currentUser.getAge();
        String userSex = normalize(currentUser.getSex());
        String userOrientation = normalize(currentUser.getSexOrientation());

        Integer minAge = article.getMinAge();
        Integer maxAge = article.getMaxAge();
        String articleSex = normalize(article.getSex());
        String articleOrientation = normalize(article.getSexualOrientation());

        if (minAge != null || maxAge != null) {
            if (userAge <= 0) {
                return false;
            }
            if (minAge != null && userAge < minAge) {
                return false;
            }
            if (maxAge != null && userAge > maxAge) {
                return false;
            }
        }

        if (articleSex != null && !articleSex.isEmpty()) {
            if (userSex == null || userSex.isEmpty() || !userSex.equals(articleSex)) {
                return false;
            }
        }

        if (articleOrientation != null && !articleOrientation.isEmpty()) {
            if (userOrientation == null || userOrientation.isEmpty() || !userOrientation.equals(articleOrientation)) {
                return false;
            }
        }

        return true;
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.toLowerCase();
    }

    // ==================== SETTINGS PAGE ====================
    private Node createSettingsPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        page.setTop(createHeader("Settings", true));
        
        VBox list = new VBox();
        String[] items = {"Profile", "Appearance", "Notifications", "Account", "My Data", "Privacy"};
        String[] icons = {"profile.png", "appearance.png", "bell.png", "profile.png", "data.png", "privacy.png"};
        String[] emojis = {"👤", "🎨", "🔔", "👤", "📊", "🔒"};
        
        for (int i = 0; i < items.length; i++) {
            HBox item = createListItem(icons[i], emojis[i], items[i]);
            if (items[i].equals("Profile")) {
                item.setOnMouseClicked(e -> navigateTo(PROFILE_PAGE));
            }
            else if (items[i].equals("Appearance")) {
                item.setOnMouseClicked(e -> navigateTo(APPEARANCE_PAGE));
            }
            else if (items[i].equals("Notifications")) {
                item.setOnMouseClicked(e -> navigateTo(NOTIF_SETTINGS_PAGE));
            }
            else if (items[i].equals("My Data")) {
                item.setOnMouseClicked(e -> navigateTo(MY_DATA_PAGE));
            }
            list.getChildren().add(item);
            if (i < items.length - 1) list.getChildren().add(createDivider());
        }
        
        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    private Node createMyDataPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        HBox header = createHeader("My Data", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        // View section
        Label viewTitle = new Label("View your stored data");
        viewTitle.setFont(Appearance.boldFont(18));

        Label viewDesc = new Label(
                "See the appointments and home test kit orders saved to your account."
        );
        viewDesc.setWrapText(true);

        Button viewButton = new Button("View my stored data");
        viewButton.setMaxWidth(Double.MAX_VALUE);
        viewButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + Appearance.PRIMARY_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: " + Appearance.PRIMARY_HEX + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 5;" +
                "-fx-background-radius: 5;"
        );
        viewButton.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("MY STORED DATA\n");
            sb.append("==============\n\n");
            sb.append("APPOINTMENTS\n");
            sb.append("------------\n");
            if (currentUser.getAppointments() == null || currentUser.getAppointments().isEmpty()) {
                sb.append("No appointments found.\n");
            } else {
                for (Object appointment : currentUser.getAppointments()) {
                    sb.append(String.valueOf(appointment)).append("\n");
                    sb.append("---\n");
                }
            }
            sb.append("\nHOME TEST KIT ORDERS\n");
            sb.append("--------------------\n");
            if (currentUser.getBookingTestKits() == null || currentUser.getBookingTestKits().isEmpty()) {
                sb.append("No home test kit orders found.\n");
            } else {
                for (Object kit : currentUser.getBookingTestKits()) {
                    sb.append(String.valueOf(kit)).append("\n");
                    sb.append("---\n");
                }
            }

            TextArea textArea = new TextArea(sb.toString());
            textArea.setWrapText(true);
            textArea.setEditable(false);
            textArea.setPrefWidth(500);
            textArea.setPrefHeight(400);

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("My Stored Data");
            dialog.setHeaderText("View stored data");
            dialog.getDialogPane().setContent(textArea);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.showAndWait();
        });

        // Download section
        Label downloadTitle = new Label("Download your stored data");
        downloadTitle.setFont(Appearance.boldFont(18));

        Label downloadDesc = new Label(
                "Download a copy of your saved appointments and home test kit orders."
        );
        downloadDesc.setWrapText(true);

        Button downloadButton = new Button("Download my stored data");
        downloadButton.setMaxWidth(Double.MAX_VALUE);
        downloadButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + Appearance.PRIMARY_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: " + Appearance.PRIMARY_HEX + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 5;" +
                "-fx-background-radius: 5;"
        );
        downloadButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save My Data");
            fileChooser.setInitialFileName("my_data.txt");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Text Files", "*.txt")
            );

            File file = fileChooser.showSaveDialog(null);
            if (file == null) return;

            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("MY STORED DATA");
                writer.println("==============");
                writer.println();
                writer.println("APPOINTMENTS");
                writer.println("------------");
                if (currentUser.getAppointments() == null || currentUser.getAppointments().isEmpty()) {
                    writer.println("No appointments found.");
                } else {
                    for (Appointment appointment : currentUser.getAppointments()) {
                        writer.println(appointment.toString());
                        writer.println("---");
                    }
                }
                writer.println();
                writer.println("HOME TEST KIT ORDERS");
                writer.println("--------------------");
                if (currentUser.getBookingTestKits() == null || currentUser.getBookingTestKits().isEmpty()) {
                    writer.println("No home test kit orders found.");
                } else {
                    for (Object kit : currentUser.getBookingTestKits()) {
                        writer.println(String.valueOf(kit));
                        writer.println("---");
                    }
                }

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Download complete");
                success.setHeaderText("Your data has been saved");
                success.setContentText("File saved successfully.");
                success.showAndWait();

            } catch (IOException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Download Failed");
                alert.setHeaderText("Could not save file");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        });

        // Delete section
        Label deleteTitle = new Label("Delete your stored data");
        deleteTitle.setFont(Appearance.boldFont(18));

        Label description = new Label(
                "You can delete all appointments and home test kit orders stored for your account.\n" +
                "Your login and account details will remain, but this action cannot be undone."
        );
        description.setWrapText(true);

        Button deleteButton = new Button("Delete all my stored data");
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setStyle(
                "-fx-background-color: " + Appearance.PRIMARY_HEX + ";" +
                "-fx-text-fill: " + Appearance.BACKGROUND_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 5;"
        );

        deleteButton.setOnAction(e -> {
            Long userId = tokenManager.getUserId();
            String email = tokenManager.getUserEmail();
            if (userId == null || email == null || email.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Not signed in");
                alert.setHeaderText("No user session found");
                alert.setContentText("You need to be signed in to delete your stored data.");
                alert.showAndWait();
                return;
            }

            AuthenticationService authService = new AuthenticationService();

            Dialog<String> passwordDialog = new Dialog<>();
            passwordDialog.setTitle("Confirm your password");
            passwordDialog.setHeaderText("Enter your account password to continue");

            PasswordField passwordField = new PasswordField();
            passwordField.setPromptText("Password");
            passwordField.setMaxWidth(200);

            Label errorLabel = new Label();
            errorLabel.setTextFill(Color.RED);
            errorLabel.setVisible(false);

            VBox dialogContent = new VBox(10);
            dialogContent.setPadding(new Insets(20));
            dialogContent.setAlignment(Pos.CENTER);
            dialogContent.getChildren().addAll(passwordField, errorLabel);

            passwordDialog.getDialogPane().setContent(dialogContent);
            passwordDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Button okButton = (Button) passwordDialog.getDialogPane().lookupButton(ButtonType.OK);
            okButton.setOnAction(event -> {
                String password = passwordField.getText();
                errorLabel.setVisible(false);

                if (password == null || password.isEmpty()) {
                    errorLabel.setText("Password is required");
                    errorLabel.setVisible(true);
                    event.consume();
                    return;
                }

                LoginRequest loginRequest = new LoginRequest();
                loginRequest.setEmail(email);
                loginRequest.setPassword(password);

                try {
                    authService.login(loginRequest);
                    passwordDialog.setResult(password);
                } catch (Exception ex) {
                    errorLabel.setText(ex.getMessage());
                    errorLabel.setVisible(true);
                    passwordField.clear();
                    event.consume();
                }
            });

            passwordDialog.showAndWait().ifPresent(pwd -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Delete my data");
                confirm.setHeaderText("Delete all stored data?");
                confirm.setContentText("This will permanently delete your appointments and home test kit orders from Pinecone.");
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        try {
                            authService.deleteUserData();
                            currentUser.getAppointments().clear();
                            currentUser.getBookingTestKits().clear();
                            Alert success = new Alert(Alert.AlertType.INFORMATION);
                            success.setTitle("Data deleted");
                            success.setHeaderText("Your stored data has been deleted");
                            success.setContentText("Any future bookings or orders will appear here as new data.");
                            success.showAndWait();
                            navigateTo(SETTINGS_PAGE);
                        } catch (Exception ex) {
                            Alert error = new Alert(Alert.AlertType.ERROR);
                            error.setTitle("Error");
                            error.setHeaderText("Could not delete your data");
                            error.setContentText(ex.getMessage());
                            error.showAndWait();
                        }
                    }
                });
            });
        });

        // How we use your data section
        Label explanationTitle = new Label("How we use your data");
        explanationTitle.setFont(Appearance.boldFont(18));
        explanationTitle.setWrapText(true);

        Label dataExplanation = new Label(
                "We collect a small amount of personal information to help tailor your experience within the app. This includes your name, age, sex, and sexual orientation. We use this information to personalise the articles and guidance shown on your home page, helping ensure the content you see is relevant and appropriate for you.\n" +
                "Your data is stored securely in a protected database and is only accessible to authorised systems. We do not sell your information or use it for advertising purposes. If you choose to book an appointment with a clinic through the app, relevant details you have provided may be shared with that clinic to support your care. You can request to delete your data at any time within the app settings."
        );
        dataExplanation.setWrapText(true);

        content.getChildren().addAll(viewTitle, viewDesc, viewButton, downloadTitle, downloadDesc, downloadButton, deleteTitle, description, deleteButton, explanationTitle, dataExplanation);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);

        return page;
    }

    // ==================== PROFILE PAGE ====================
    private Node createProfilePage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        
        // Header with back button
        HBox header = createHeader("Profile", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        
        Long profileUserId = tokenManager.getUserId();
        if (profileUserId != null) {
            AuthenticationService authService = new AuthenticationService();
            try {
                AuthenticationService.BackendUser backendUser = authService.getCurrentUserProfile();
                if (backendUser != null) {
                    if (backendUser.getAge() != null) {
                        currentUser.updateAge(backendUser.getAge());
                    }
                    if (backendUser.getSex() != null) {
                        currentUser.updateSex(backendUser.getSex());
                    }
                    if (backendUser.getSexualOrientation() != null) {
                        currentUser.updateSexOrientation(backendUser.getSexualOrientation());
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // User Information Section
        VBox userInfo = new VBox(10);
        userInfo.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-border-color: rgba(7,57,60,0.12); -fx-border-radius: 5;");
        
        Label nameLabel = new Label("Name: " + currentUser.getName());
        nameLabel.setFont(Appearance.font(16));
        nameLabel.setWrapText(true);

        Label emailLabel = new Label("Email: " + currentUser.getEmail());
        emailLabel.setFont(Appearance.font(16));
        emailLabel.setWrapText(true);

        Label personalisationTitle = new Label("Personal details for tailored advice");
        personalisationTitle.setFont(Appearance.boldFont(16));
        personalisationTitle.setWrapText(true);

        Label personalisationInfo = new Label("Your age, sex and sexual orientation are only used inside this app to tailor advice. They are not shown to other people.");
        personalisationInfo.setWrapText(true);

        HBox ageRow = new HBox(10);
        ageRow.setAlignment(Pos.CENTER_LEFT);
        Label ageLabel = new Label("Age:");
        TextField ageField = new TextField();
        if (currentUser.getAge() > 0) {
            ageField.setText(String.valueOf(currentUser.getAge()));
        }
        ageField.setPromptText("Enter your age");
        ageField.setPrefWidth(80);
        ageRow.getChildren().addAll(ageLabel, ageField);

        HBox sexRow = new HBox(10);
        sexRow.setAlignment(Pos.CENTER_LEFT);
        Label sexLabel = new Label("Sex:");
        ComboBox<String> sexCombo = new ComboBox<>();
        sexCombo.getItems().addAll("Female", "Male", "Intersex", "Prefer not to say");
        if (currentUser.getSex() != null && !currentUser.getSex().isEmpty()) {
            sexCombo.setValue(currentUser.getSex());
        }
        sexCombo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(sexCombo, Priority.ALWAYS);
        sexRow.getChildren().addAll(sexLabel, sexCombo);

        VBox orientationRow = new VBox(6);
        Label orientationLabel = new Label("Sexual orientation:");
        ComboBox<String> orientationCombo = new ComboBox<>();
        orientationCombo.getItems().addAll(
                "Heterosexual",
                "Homosexual",
                "Bisexual",
                "Asexual",
                "Other",
                "Prefer not to say"
        );
        if (currentUser.getSexOrientation() != null && !currentUser.getSexOrientation().isEmpty()) {
            orientationCombo.setValue(currentUser.getSexOrientation());
        }
        orientationCombo.setMaxWidth(Double.MAX_VALUE);
        orientationRow.getChildren().addAll(orientationLabel, orientationCombo);

        Button saveDetailsButton = new Button("Save personal details");
        saveDetailsButton.setMaxWidth(Double.MAX_VALUE);
        saveDetailsButton.setStyle(Appearance.primaryButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-padding: 8;");
        saveDetailsButton.setOnAction(e -> {
            boolean updated = false;
            Integer backendAge = null;
            String backendSex = null;
            String backendOrientation = null;

            String ageText = ageField.getText() != null ? ageField.getText().trim() : "";
            if (!ageText.isEmpty()) {
                try {
                    int age = Integer.parseInt(ageText);
                    if (currentUser.updateAge(age)) {
                        updated = true;
                        backendAge = age;
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Invalid age");
                        alert.setHeaderText(null);
                        alert.setContentText("Please enter a valid age greater than 10 and less than 100.");
                        alert.showAndWait();
                        return;
                    }
                } catch (NumberFormatException ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Invalid age");
                    alert.setHeaderText(null);
                    alert.setContentText("Please enter a number for your age.");
                    alert.showAndWait();
                    return;
                }
            }

            String selectedSex = sexCombo.getValue();
            if (selectedSex != null && !selectedSex.isEmpty()) {
                if (currentUser.updateSex(selectedSex)) {
                    updated = true;
                    backendSex = selectedSex;
                }
            }

            String selectedOrientation = orientationCombo.getValue();
            if (selectedOrientation != null && !selectedOrientation.isEmpty()) {
                if (currentUser.updateSexOrientation(selectedOrientation)) {
                    updated = true;
                    backendOrientation = selectedOrientation;
                }
            }

            if (updated) {
                Long userId = tokenManager.getUserId();
                if (userId != null) {
                    AuthenticationService authService = new AuthenticationService();
                    try {
                        authService.updateCurrentUserProfile(backendAge, backendSex, backendOrientation);
                    } catch (Exception ex) {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Could not save to server");
                        error.setHeaderText(null);
                        error.setContentText("Your details are saved on this device, but we could not update them on the server right now.");
                        error.showAndWait();
                    }
                }
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Details saved");
                alert.setHeaderText(null);
                alert.setContentText("Your details have been saved. Advice on the home screen will now be tailored to you.");
                alert.showAndWait();
            }
        });

        userInfo.getChildren().addAll(
                nameLabel,
                emailLabel,
                personalisationTitle,
                personalisationInfo,
                ageRow,
                sexRow,
                orientationRow,
                saveDetailsButton
        );
        
        // PIN Security Section
        VBox pinSection = new VBox(15);
        pinSection.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-border-color: " + Appearance.ACCENT_HEX + "; -fx-border-radius: 5;");
        
        Label pinTitle = new Label("🔐 PIN Security");
        pinTitle.setFont(Appearance.boldFont(18));
        pinTitle.setWrapText(true);
        
        PinManager pinManager = PinManager.getInstance();
        Label pinStatus = new Label();
        pinStatus.setFont(Appearance.font(14));
        pinStatus.setWrapText(true);
        
        if (pinManager.isPinSet()) {
            pinStatus.setText("PIN is currently set. You can change it or remove it below.");
        } else {
            pinStatus.setText("Set up a 4-digit PIN to add an extra layer of security to your app.");
        }
        
        Button setPinBtn = new Button(pinManager.isPinSet() ? "Change PIN" : "Set Up PIN");
        setPinBtn.setMaxWidth(Double.MAX_VALUE);
        setPinBtn.setStyle(Appearance.accentButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(16) + "px; -fx-padding: 12;");
        setPinBtn.setOnAction(e -> showSetupPinDialog());
        
        Button removePinBtn = new Button("Remove PIN");
        removePinBtn.setMaxWidth(Double.MAX_VALUE);
        removePinBtn.setStyle(Appearance.primaryButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-padding: 10;");
        removePinBtn.setOnAction(e -> {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Remove PIN");
            confirmAlert.setHeaderText("Are you sure?");
            confirmAlert.setContentText("This will remove your PIN security. You can set it up again later.");
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    pinManager.clearPin();
                    navigateTo(PROFILE_PAGE); // Refresh the page
                }
            });
        });
        removePinBtn.setVisible(pinManager.isPinSet());
        removePinBtn.setManaged(pinManager.isPinSet());
        
        pinSection.getChildren().addAll(pinTitle, pinStatus, setPinBtn, removePinBtn);
        
        // Logout Section
        VBox logoutSection = new VBox(15);
        logoutSection.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-border-color: rgba(7,57,60,0.12); -fx-border-radius: 5;");
        
        Label logoutTitle = new Label("🚪 Account");
        logoutTitle.setFont(Appearance.boldFont(18));
        logoutTitle.setWrapText(true);
        
        Label logoutDesc = new Label("Sign out of your account. You'll need to sign in again to access the app.");
        logoutDesc.setFont(Appearance.font(14));
        logoutDesc.setWrapText(true);
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle(Appearance.primaryButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(16) + "px; -fx-padding: 12;");
        logoutBtn.setOnAction(e -> handleLogout());
        
        logoutSection.getChildren().addAll(logoutTitle, logoutDesc, logoutBtn);
        
        content.getChildren().addAll(userInfo, pinSection, logoutSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    private Node createNotifSettingsPage(){
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        HBox header = createHeader("Notifications", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        //Neutral notification settings
        VBox content = new VBox(14);
        content.setPadding(new Insets(20));

        Label neutralIntro = new Label("Change content of notifications to be non explicit.");
        neutralIntro.setTextFill(Color.GRAY);

        javafx.scene.control.CheckBox neutralToggle = new javafx.scene.control.CheckBox("Neutral notifications");
        neutralToggle.setSelected(false);
        neutralToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");




        content.getChildren().addAll(neutralIntro, neutralToggle);



        /// ////////////////

        //Custom notification settings
        CustomSettings.Store store = new CustomSettings.Store();
        CustomSettings.Formatter formatter = new CustomSettings.Formatter();
        CustomSettings settings = store.load();

        //VBox content = new VBox(14);
        //content.setPadding(new Insets(20));

        Label intro = new Label("Customise notification titles and messages.");
        intro.setTextFill(Color.GRAY);


        javafx.scene.control.CheckBox customToggle = new javafx.scene.control.CheckBox("Custom notifications");
        customToggle.setSelected(false);
        customToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");

        Runnable updateToggleStyle = () -> {
            if (customToggle.isSelected()) {
                customToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.ACCENT_HEX + ";");
            } else {
                customToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");
            }
        };
        updateToggleStyle.run();

        Label typeLabel = new Label("Notification type");
        typeLabel.setFont(Appearance.boldFont(14));
        typeLabel.setWrapText(true);

        ComboBox<CustomSettings.NotificationType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(CustomSettings.NotificationType.values());
        typeCombo.setMaxWidth(Double.MAX_VALUE);

        javafx.scene.control.CheckBox enabledCheck = new javafx.scene.control.CheckBox("Enabled");
        enabledCheck.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");

        Label titleLabel = new Label("Type your custom title here");
        titleLabel.setFont(Appearance.boldFont(14));
        titleLabel.setWrapText(true);

        TextField titleField = new TextField();
        titleField.setPromptText("e.g. Reminder, Update, Pinecone");

        Label bodyLabel = new Label("Type your notification description here");
        bodyLabel.setFont(Appearance.boldFont(14));
        bodyLabel.setWrapText(true);

        TextArea bodyArea = new TextArea();
        bodyArea.setPromptText("e.g. Your appointment is on {date} at {time}");
        bodyArea.setWrapText(true);
        bodyArea.setPrefRowCount(4);

        Label previewTitle = new Label();
        previewTitle.setFont(Appearance.boldFont(16));
        previewTitle.setWrapText(true);

        Label previewBody = new Label();
        previewBody.setWrapText(true);

        VBox previewBox = new VBox(6, new Label("Preview"), previewTitle, previewBody);
        previewBox.setPadding(new Insets(12));
        previewBox.setStyle("-fx-background-color: white; -fx-border-color: rgba(7,57,60,0.12); -fx-border-radius: 10; -fx-background-radius: 10;");

        Button saveBtn = new Button("Save");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle(
                "-fx-background-color: " + Appearance.ACCENT_HEX + ";" +
                        "-fx-text-fill: " + Appearance.PRIMARY_HEX + ";" +
                        "-fx-font-size: " + Appearance.scaledSize(14) + "px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );

        Button resetBtn = new Button("Reset to defaults");
        resetBtn.setMaxWidth(Double.MAX_VALUE);
        resetBtn.setStyle(
                "-fx-background-color: " + Appearance.PRIMARY_HEX + ";" +
                        "-fx-text-fill: " + Appearance.BACKGROUND_HEX + ";" +
                        "-fx-font-size: " + Appearance.scaledSize(14) + "px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );

        Runnable updateEnabledStyle = () -> {
            if (enabledCheck.isSelected()) {
                enabledCheck.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.ACCENT_HEX + ";");
            } else {
                enabledCheck.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");
            }
        };

        Runnable loadSelectedIntoUI = () -> {
            CustomSettings.NotificationType t = typeCombo.getValue();
            if (t == null) return;

            enabledCheck.setSelected(settings.isEnabled(t));
            titleField.setText(settings.getTitleTemplate(t));
            bodyArea.setText(settings.getBodyTemplate(t));
            updateEnabledStyle.run();
        };

        java.util.function.Function<CustomSettings.NotificationType, java.util.Map<String, String>> previewTokensFor = (t) -> {
            if (t == null) return java.util.Map.of();
            return switch (t) {
                case APPOINTMENT_REMINDER -> java.util.Map.of(
                        "appointment", "General Checkup",
                        "location", "Main Clinic",
                        "date", "27 Feb",
                        "time", "09:00"
                );
                case TEST_RESULT_READY -> java.util.Map.of("testName", "Chlamydia");
                case NEW_ARTICLE -> java.util.Map.of("topic", "sexual health");
                case TEST_KIT_ORDERED -> java.util.Map.of("orderId", "1001");
                case TEST_KIT_DELIVERED -> java.util.Map.of("orderId", "1001");
            };
        };

        Runnable updatePreview = () -> {
            CustomSettings.NotificationType t = typeCombo.getValue();
            if (t == null) return;

            java.util.Map<String, String> tokens = previewTokensFor.apply(t);

            String title = formatter.format(titleField.getText(), tokens);
            String body  = formatter.format(bodyArea.getText(), tokens);

            previewTitle.setText(title.isBlank() ? "(No title)" : title);
            previewBody.setText(body.isBlank() ? "(No message)" : body);
        };

        typeCombo.setOnAction(e -> {
            loadSelectedIntoUI.run();
            updatePreview.run();
        });

        enabledCheck.setOnAction(e -> {
            updateEnabledStyle.run();
            updatePreview.run();
        });

        titleField.textProperty().addListener((obs, o, n) -> updatePreview.run());
        bodyArea.textProperty().addListener((obs, o, n) -> updatePreview.run());

        saveBtn.setOnAction(e -> {
            CustomSettings.NotificationType t = typeCombo.getValue();
            if (t == null) return;

            settings.setEnabled(t, enabledCheck.isSelected());
            settings.setTitleTemplate(t, titleField.getText());
            settings.setBodyTemplate(t, bodyArea.getText());

            store.save(settings);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Saved");
            alert.setHeaderText(null);
            alert.setContentText("Notification settings saved.");
            alert.showAndWait();
        });

        resetBtn.setOnAction(e -> {
            CustomSettings defaults = new CustomSettings();

            for (CustomSettings.NotificationType t : CustomSettings.NotificationType.values()) {
                settings.setEnabled(t, defaults.isEnabled(t));
                settings.setTitleTemplate(t, defaults.getTitleTemplate(t));
                settings.setBodyTemplate(t, defaults.getBodyTemplate(t));
            }

            store.save(settings);
            loadSelectedIntoUI.run();
            updatePreview.run();
        });


        VBox advancedPanel = new VBox(14,
                typeLabel, typeCombo,
                enabledCheck,
                titleLabel, titleField,
                bodyLabel, bodyArea,
                previewBox,
                saveBtn, resetBtn
        );

        advancedPanel.setVisible(customToggle.isSelected());
        advancedPanel.setManaged(customToggle.isSelected());

        neutralToggle.setOnAction(e -> {
            if (neutralToggle.isSelected()) {
                customToggle.setSelected(false);
                advancedPanel.setVisible(false);
                advancedPanel.setManaged(false);
                neutralToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.ACCENT_HEX + ";");
                updateEnabledStyle.run();
                updateToggleStyle.run();
                notificationStyle = 1;
            }
            else{
                neutralToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");
                notificationStyle = 0;
            }
            System.out.println(notificationStyle);
        });

        customToggle.setOnAction(e -> {
            updateToggleStyle.run();
            boolean on = customToggle.isSelected();
            advancedPanel.setVisible(on);
            advancedPanel.setManaged(on);

            if (on) {
                neutralToggle.setSelected(false);
                neutralToggle.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Appearance.PRIMARY_HEX + ";");
                if (typeCombo.getValue() == null) {
                    typeCombo.getSelectionModel().select(CustomSettings.NotificationType.APPOINTMENT_REMINDER);
                }
                loadSelectedIntoUI.run();
                updatePreview.run();
                notificationStyle = 2;
            }
            else {
                notificationStyle = 0;}
            System.out.println(notificationStyle);

        });


        typeCombo.getSelectionModel().select(CustomSettings.NotificationType.APPOINTMENT_REMINDER);
        loadSelectedIntoUI.run();
        updatePreview.run();
        updateEnabledStyle.run();

        content.getChildren().addAll(
                intro,
                customToggle,
                advancedPanel
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scroll);

        return page;
    }

    private void showSetupPinDialog() {
        Dialog<String> dialog = new Dialog<>();
        PinManager pinManager = PinManager.getInstance();
        dialog.setTitle(pinManager.isPinSet() ? "Change PIN" : "Set Up PIN");
        dialog.setHeaderText("Enter a 4-digit PIN");
        
        // Create the PIN input fields
        VBox dialogContent = new VBox(10);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setAlignment(Pos.CENTER);
        
        Label instructionLabel = new Label("Please enter a 4-digit PIN:");
        instructionLabel.setFont(Appearance.font(14));
        
        PasswordField pinField1 = new PasswordField();
        pinField1.setPromptText("Enter PIN");
        pinField1.setMaxWidth(200);
        pinField1.setStyle("-fx-font-size: " + Appearance.scaledSize(20) + "px; -fx-alignment: center;");
        
        // Limit input to 4 digits
        pinField1.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d{0,4}")) {
                pinField1.setText(oldValue);
            }
        });
        
        Label confirmLabel = new Label("Confirm PIN:");
        confirmLabel.setFont(Appearance.font(14));
        
        PasswordField pinField2 = new PasswordField();
        pinField2.setPromptText("Confirm PIN");
        pinField2.setMaxWidth(200);
        pinField2.setStyle("-fx-font-size: " + Appearance.scaledSize(20) + "px; -fx-alignment: center;");
        
        // Limit input to 4 digits
        pinField2.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d{0,4}")) {
                pinField2.setText(oldValue);
            }
        });
        
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);
        
        dialogContent.getChildren().addAll(instructionLabel, pinField1, confirmLabel, pinField2, errorLabel);
        
        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Handle OK button to validate before closing
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String pin1 = pinField1.getText();
            String pin2 = pinField2.getText();
            
            // Clear previous error
            errorLabel.setVisible(false);
            
            if (pin1.length() != 4) {
                errorLabel.setText("PIN must be exactly 4 digits");
                errorLabel.setVisible(true);
                event.consume(); // Prevent dialog from closing
                return;
            }
            
            if (!pin1.equals(pin2)) {
                errorLabel.setText("PINs do not match");
                errorLabel.setVisible(true);
                event.consume(); // Prevent dialog from closing
                return;
            }
            
            // PIN is valid, try to set it
            if (pinManager.setPin(pin1)) {
                dialog.setResult(pin1);
                dialog.close();
                
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText("PIN Set Successfully");
                successAlert.setContentText("Your PIN has been set. The app will ask for it when you start.");
                successAlert.showAndWait();
                navigateTo(PROFILE_PAGE); // Refresh the page
            } else {
                errorLabel.setText("Failed to set PIN. Please try again.");
                errorLabel.setVisible(true);
                event.consume(); // Prevent dialog from closing
            }
        });
        
        dialog.showAndWait();
    }
    
    /**
     * Handle user logout
     * Clears authentication data and returns to login screen
     */
    private void handleLogout() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout");
        confirmAlert.setHeaderText("Are you sure you want to logout?");
        confirmAlert.setContentText("You'll need to sign in again to access the app.");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Clear authentication data
                AuthenticationService authService = new AuthenticationService();
                authService.logout();
                
                // Open login screen
                LoginUI loginUI = new LoginUI();
                Stage loginStage = new Stage();
                loginUI.start(loginStage);
                
                // Close current window
                primaryStage.close();
            }
        });
    }

    // ==================== BOOKINGS AND RESULTS PAGE ====================
    private Node createBookingsAndResultsPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        page.setTop(createHeader("Bookings and Results", true));

        VBox list = new VBox();

        HBox bookAppointmentItem = createListItem("calendar.png", "📅", "Book an appointment");
        bookAppointmentItem.setOnMouseClicked(e -> navigateTo(BOOK_APPOINTMENT_PAGE));
        list.getChildren().add(bookAppointmentItem);
        list.getChildren().add(createDivider());
        HBox myAppointmentsItem = createListItem("calendar.png", "📁", "My appointments");
        myAppointmentsItem.setOnMouseClicked(e -> navigateTo(MY_APPOINTMENTS_PAGE));
        list.getChildren().add(myAppointmentsItem);
        list.getChildren().add(createDivider());

        HBox homeTestKitItem = createListItem("calendar.png", "📅", "Order home test kit");
        homeTestKitItem.setOnMouseClicked(e -> navigateTo(HOME_TEST_KIT_PAGE));
        list.getChildren().add(homeTestKitItem);
        list.getChildren().add(createDivider());

        HBox testResultsItem = createListItem("search.png", "📁", "My test results");
        testResultsItem.setOnMouseClicked(e -> navigateTo(TEST_RESULTS_PAGE));
        list.getChildren().add(testResultsItem);

        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);

        return page;
    }


    // ==================== BOOK AN APPOINTMENT PAGE ====================
    private Node createBookAppointmentPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        // Header with back button
        HBox header = createHeader("Book Appointment", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        ScrollPane scrollPane = new ScrollPane(
                AppointmentBookingUI.createBookingForm(appt -> {
                    currentUser.addAppointment(appt);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM HH:mm");
                    String content = "You booked an appointment: " + appt.getTitle()
                            + " at " + appt.getLocation()
                            + " on " + appt.getDateTime().format(formatter);
                    notifications.add(0, new Notification(
                            "Appointment Booked",
                            content,
                            "Just now"
                    ));
                })
        );
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);

        return page;
    }
    // ==================== MY APPOINTMENTS PAGE ====================
    private Node createMyAppointmentsPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        HBox header = createHeader("My Appointments", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        VBox content = new VBox(0);
        content.setPadding(new Insets(0));

        List<Appointment> appointments;
        try {
            Long userId = tokenManager.getUserId();
            if (userId != null) {
                appointments = appointmentClient.getUserAppointments(userId);
            } else {
                appointments = new ArrayList<>(currentUser.getAppointments());
            }
        } catch (Exception e) {
            appointments = new ArrayList<>(currentUser.getAppointments());
        }

        appointments.sort(Comparator.comparing(Appointment::getDateTime));

        if (appointments.isEmpty()) {
            Label emptyLabel = new Label("You have no appointments yet.");
            emptyLabel.setPadding(new Insets(20));
            emptyLabel.setFont(Appearance.font(16));
            emptyLabel.setWrapText(true);
            emptyLabel.setTextFill(Color.GRAY);
            content.getChildren().add(emptyLabel);
        } else {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM yyyy • HH:mm");

            for (Appointment appt : appointments) {
                VBox item = new VBox(5);
                item.setPadding(new Insets(15, 20, 15, 20));

                HBox topRow = new HBox(10);
                topRow.setAlignment(Pos.CENTER_LEFT);

                String title = appt.getTitle() != null && !appt.getTitle().isEmpty()
                        ? appt.getTitle()
                        : "Appointment";
                Label titleLabel = new Label(title);
                titleLabel.setFont(Appearance.boldFont(16));
                titleLabel.setWrapText(true);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label dateLabel = new Label(appt.getDateTime().format(dateTimeFormatter));
                dateLabel.setFont(Appearance.font(12));
                dateLabel.setWrapText(true);
                dateLabel.setTextFill(Color.GRAY);

                topRow.getChildren().addAll(titleLabel, spacer, dateLabel);

                Label locationLabel = new Label("Location: " + appt.getLocation());
                locationLabel.setFont(Appearance.font(14));
                locationLabel.setWrapText(true);
                locationLabel.setTextFill(Color.web(Appearance.PRIMARY_HEX));

                item.getChildren().addAll(topRow, locationLabel);

                content.getChildren().add(item);
                content.getChildren().add(createDivider());
            }
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);

        return page;
    }

    // ==================== HOME TEST KIT PAGE ====================
    private Node createHomeTestKitPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        
        // Header with back button
        HBox header = createHeader("Order Home Kit", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        
        Button historyBtn = createIconButton(null, "🕒", 24);
        historyBtn.setTooltip(new Tooltip("Order History"));
        historyBtn.setOnAction(e -> navigateTo(HOME_KIT_HISTORY_PAGE));
        header.getChildren().add(historyBtn);
        
        page.setTop(header);
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        
        // Kit Selection
        Label kitLabel = new Label("Select Test Kit:");
        kitLabel.setFont(Appearance.boldFont(16));
        kitLabel.setWrapText(true);
        
        ComboBox<String> kitCombo = new ComboBox<>();
        List<HomeKitClient.BackendHomeKit> availableKits = new ArrayList<>();
        try {
            HomeKitClient homeKitClient = new HomeKitClient();
            List<HomeKitClient.BackendHomeKit> kits = homeKitClient.getAvailableKits();
            if (kits != null) {
                for (HomeKitClient.BackendHomeKit kit : kits) {
                    if (kit != null && kit.getName() != null && !kit.getName().isBlank() && kit.isActive()) {
                        availableKits.add(kit);
                        kitCombo.getItems().add(kit.getName());
                    }
                }
            }
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Could not load home test kits");
            alert.setContentText("Please check your connection and try again.");
            alert.showAndWait();
        }
        kitCombo.setPromptText("Choose a kit...");
        kitCombo.setMaxWidth(Double.MAX_VALUE);
        kitCombo.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-padding: 5;");
        
        // Shipping Address
        Label addressLabel = new Label("Shipping Address:");
        addressLabel.setFont(Appearance.boldFont(16));
        addressLabel.setWrapText(true);
        
        TextArea addressArea = new TextArea();
        addressArea.setPromptText("Enter your full address...");
        addressArea.setPrefRowCount(4);
        addressArea.setWrapText(true);
        addressArea.setStyle("-fx-font-size: " + Appearance.scaledSize(14) + "px;");
        
        // Information Box
        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-border-color: " + Appearance.ACCENT_HEX + "; -fx-border-radius: 5;");
        Label infoTitle = new Label("How it works");
        infoTitle.setFont(Appearance.boldFont(14));
        infoTitle.setWrapText(true);
        Label infoText = new Label("1. Order your discreetly packaged kit.\n2. Collect your samples at home.\n3. Return using the free postage label.\n4. Get results in this app within 3-5 days.");
        infoText.setWrapText(true);
        infoBox.getChildren().addAll(infoTitle, infoText);
        
        // Order Button
        Button orderBtn = new Button("Order Now");
        orderBtn.setMaxWidth(Double.MAX_VALUE);
        orderBtn.setStyle(Appearance.primaryButtonStyle() + "-fx-font-size: " + Appearance.scaledSize(16) + "px; -fx-padding: 12;");
        
        orderBtn.setOnAction(e -> {
            String selectedKit = kitCombo.getValue();
            String address = addressArea.getText();

            if (!OrderTestKits.validateOrder(selectedKit, address)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Missing Information");
                alert.setContentText("Please select a kit and enter your shipping address.");
                alert.showAndWait();
                return;
            }

            Long userId = tokenManager.getUserId();
            if (userId == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Not signed in");
                alert.setContentText("You must sign in before ordering a home test kit.");
                alert.showAndWait();
                return;
            }

            HomeKitClient.BackendHomeKit selectedHomeKit = null;
            if (!availableKits.isEmpty() && selectedKit != null) {
                for (HomeKitClient.BackendHomeKit kit : availableKits) {
                    if (selectedKit.equals(kit.getName())) {
                        selectedHomeKit = kit;
                        break;
                    }
                }
            }

            if (selectedHomeKit == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Kit not available");
                alert.setContentText("The selected kit could not be matched to the clinic list.");
                alert.showAndWait();
                return;
            }

            HomeKitClient.BackendHomeKitOrder backendOrder;
            try {
                HomeKitClient homeKitClient = new HomeKitClient();
                backendOrder = homeKitClient.createOrder(userId, selectedHomeKit.getId(), address);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Order Failed");
                alert.setContentText("Could not place order with the clinic. Please try again.");
                alert.showAndWait();
                return;
            }

            int orderId = backendOrder.getId() != null
                    ? backendOrder.getId().intValue()
                    : currentUser.getBookingTestKits().size() + 1001;

            LocalDateTime orderTime = backendOrder.getCreatedAt() != null
                    ? backendOrder.getCreatedAt()
                    : LocalDateTime.now();

            String status = backendOrder.getStatus() != null
                    ? backendOrder.getStatus()
                    : "Processing";

            OrderTestKits booking = new OrderTestKits(
                    orderId,
                    selectedKit,
                    orderTime,
                    "Home Kit",
                    status,
                    address
            );
            currentUser.addBookingTestKit(booking);

            notifications.add(0, new Notification(
                    "Order Confirmed",
                    "Your order for " + selectedKit + " has been placed.",
                    "Just now"
            ));

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Order Placed");
            alert.setContentText("Your test kit has been ordered successfully!");
            alert.showAndWait();

            navigateTo(BOOKINGS_AND_RESULTS_PAGE);
        });
        
        content.getChildren().addAll(kitLabel, kitCombo, addressLabel, addressArea, infoBox, orderBtn);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== HOME KIT HISTORY PAGE ====================
    private Node createHomeKitHistoryPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        
        // Header with back button
        HBox header = createHeader("Order History", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);
        
        VBox content = new VBox(0);
        content.setPadding(new Insets(0));
        
        List<OrderTestKits> bookings = new ArrayList<>();

        Long userId = tokenManager.getUserId();
        if (userId != null) {
            try {
                HomeKitClient homeKitClient = new HomeKitClient();
                List<HomeKitClient.BackendHomeKitOrder> backendOrders = homeKitClient.getOrdersForUser(userId);
                if (backendOrders != null && !backendOrders.isEmpty()) {
                    for (HomeKitClient.BackendHomeKitOrder order : backendOrders) {
                        String kitName = order.getHomeKit() != null && order.getHomeKit().getName() != null
                                ? order.getHomeKit().getName()
                                : "Home Test Kit";
                        LocalDateTime orderTime = order.getCreatedAt() != null
                                ? order.getCreatedAt()
                                : LocalDateTime.now();
                        String status = order.getStatus() != null ? order.getStatus() : "Processing";
                        String address = order.getAddress();
                        int orderId = order.getId() != null ? order.getId().intValue() : 0;

                        bookings.add(new OrderTestKits(
                                orderId,
                                kitName,
                                orderTime,
                                "Home Kit",
                                status,
                                address
                        ));
                    }
                } else {
                    bookings = new ArrayList<>(currentUser.getBookingTestKits());
                }
            } catch (Exception e) {
                bookings = new ArrayList<>(currentUser.getBookingTestKits());
            }
        } else {
            bookings = new ArrayList<>(currentUser.getBookingTestKits());
        }

        bookings.sort((b1, b2) -> b2.getLocalDateTime().compareTo(b1.getLocalDateTime()));
        
        if (bookings.isEmpty()) {
            Label emptyLabel = new Label("No past orders.");
            emptyLabel.setPadding(new Insets(20));
            emptyLabel.setFont(Appearance.font(16));
            emptyLabel.setWrapText(true);
            emptyLabel.setTextFill(Color.GRAY);
            content.getChildren().add(emptyLabel);
        } else {
            for (OrderTestKits booking : bookings) {
                VBox item = new VBox(5);
                item.setPadding(new Insets(15, 20, 15, 20));
                
                HBox topRow = new HBox(10);
                topRow.setAlignment(Pos.CENTER_LEFT);
                
                Label nameLabel = new Label(booking.getKitName());
                nameLabel.setFont(Appearance.boldFont(16));
                nameLabel.setWrapText(true);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label dateLabel = new Label(booking.getDateString());
                dateLabel.setFont(Appearance.font(12));
                dateLabel.setTextFill(Color.GRAY);
                dateLabel.setWrapText(true);

                topRow.getChildren().addAll(nameLabel, spacer, dateLabel);

                Label statusLabel = new Label("Status: " + booking.getStatus());
                statusLabel.setFont(Appearance.font(14));
                statusLabel.setWrapText(true);
                statusLabel.setTextFill(Color.web(Appearance.PRIMARY_HEX));
                
                item.getChildren().addAll(topRow, statusLabel);
                
                content.getChildren().add(item);
                content.getChildren().add(createDivider());
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== TEST RESULTS PAGE ====================
    private Node createTestResultsPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        currentTestResult = null;
        currentBackendResult = null;
        currentClinicTest = null;
        
        HBox header = createHeader("Test Results", true);
        Button editBtn = createIconButton("edit.png", "✎", 15);
        Button delBtn = createIconButton("delete.png", "🗑", 15);
        Button downloadBtn = createIconButton(null, "⬇", 15);
        HBox icons = new HBox(10, editBtn, delBtn, downloadBtn);
        header.getChildren().add(icons);
        page.setTop(header);
        
        VBox content = new VBox(5);
        content.setPadding(new Insets(20));
        
        // Alert Text
        Label alertLabel = new Label("Click on a test below to reveal your results.");
        alertLabel.setTextFill(Color.RED);
        alertLabel.setWrapText(true);
        alertLabel.setMaxWidth(335); // Approx width for mobile view
        alertLabel.setPadding(new Insets(0, 0, 10, 0));
        content.getChildren().add(alertLabel);
        
        List<BackendResult> backendResults = null;
        Long userId = tokenManager.getUserId();
        if (userId != null) {
            try {
                backendResults = resultClient.getResultsForUser(userId);
            } catch (Exception e) {
                backendResults = null;
            }
        }

        final List<BackendResult> finalBackendResults = backendResults;
        downloadBtn.setOnAction(e -> {
            String email = tokenManager.getUserEmail();
            AuthenticationService authService = new AuthenticationService();

            Dialog<String> passwordDialog = new Dialog<>();
            passwordDialog.setTitle("Confirm your identity");
            passwordDialog.setHeaderText("Enter your account password to download test results");

            PasswordField passwordField = new PasswordField();
            passwordField.setPromptText("Password");
            passwordField.setMaxWidth(200);

            Label errorLabel = new Label();
            errorLabel.setTextFill(Color.RED);
            errorLabel.setVisible(false);

            VBox dialogContent = new VBox(10);
            dialogContent.setPadding(new Insets(20));
            dialogContent.setAlignment(Pos.CENTER);
            dialogContent.getChildren().addAll(passwordField, errorLabel);

            passwordDialog.getDialogPane().setContent(dialogContent);
            passwordDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            passwordDialog.setResultConverter(buttonType ->
                buttonType == ButtonType.OK ? passwordField.getText() : null);

            Button okBtn = (Button) passwordDialog.getDialogPane().lookupButton(ButtonType.OK);
            okBtn.addEventFilter(ActionEvent.ACTION, event -> {
                String password = passwordField.getText();
                errorLabel.setVisible(false);
                if (password == null || password.isEmpty()) {
                    errorLabel.setText("Password is required");
                    errorLabel.setVisible(true);
                    event.consume();
                    return;
                }
                LoginRequest loginRequest = new LoginRequest();
                loginRequest.setEmail(email);
                loginRequest.setPassword(password);
                try {
                    authService.login(loginRequest);
                } catch (Exception ex) {
                    errorLabel.setText("Incorrect password");
                    errorLabel.setVisible(true);
                    passwordField.clear();
                    event.consume();
                }
            });

            passwordDialog.showAndWait().ifPresent(pwd -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Save Test Results");
                fileChooser.setInitialFileName("test_results.txt");
                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
                File file = fileChooser.showSaveDialog(primaryStage);
                if (file == null) return;
                try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                    writer.println("TEST RESULTS");
                    writer.println("============");
                    writer.println("Generated: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
                    writer.println();
                    if (finalBackendResults != null) {
                        if (finalBackendResults.isEmpty()) {
                            writer.println("No test results found.");
                        }
                        for (BackendResult result : finalBackendResults) {
                            LocalDateTime dt = result.getResultDate() != null ? result.getResultDate() : result.getAppointmentDate();
                            String dateStr = dt != null ? dt.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")) : "Unknown date";
                            String reason = result.getReason() != null && !result.getReason().isBlank() ? result.getReason() : "Test result";
                            writer.println("Test: " + reason);
                            writer.println("Date: " + dateStr);
                            if (result.getResult() != null && !result.getResult().isBlank()) {
                                writer.println("Result: " + result.getResult());
                            }
                            if (result.getNotes() != null && !result.getNotes().isBlank()) {
                                writer.println("Notes: " + result.getNotes());
                            }
                            if (result.getClinic() != null && result.getClinic().getName() != null) {
                                writer.println("Clinic: " + result.getClinic().getName());
                            }
                            writer.println("---");
                        }
                    } else {
                        for (TestResult result : currentUser.getTestResults()) {
                            writer.println("Test: " + result.getTestType());
                            writer.println("Date: " + result.getLocalDate().format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
                            writer.println("Result: " + result.getResult());
                            writer.println("---");
                        }
                    }
                } catch (IOException ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Download Failed");
                    alert.setContentText("Could not save file: " + ex.getMessage());
                    alert.showAndWait();
                }
            });
        });

        if (backendResults != null) {
            backendResults.sort(Comparator.comparing(PineconeUI::backendResultLocalDate));
            if (backendResults.isEmpty()) {
                Label emptyLabel = new Label("No test results yet.");
                emptyLabel.setPadding(new Insets(20, 0, 0, 0));
                emptyLabel.setFont(Appearance.font(16));
                emptyLabel.setWrapText(true);
                emptyLabel.setTextFill(Color.GRAY);
                content.getChildren().add(emptyLabel);
            } else {
                Month currentMonth = null;
                for (BackendResult result : backendResults) {
                    LocalDate localDate = backendResultLocalDate(result);
                    Month month = localDate.getMonth();
                    if (currentMonth != month) {
                        currentMonth = month;
                        Label monthLabel = new Label(month.name().charAt(0) + month.name().substring(1).toLowerCase());
                        monthLabel.setFont(Appearance.boldFont(16));
                        monthLabel.setWrapText(true);
                        monthLabel.setPadding(new Insets(15, 0, 5, 0));
                        content.getChildren().add(monthLabel);
                    }

                    HBox item = new HBox(15);
                    item.setAlignment(Pos.CENTER_LEFT);
                    item.setPadding(new Insets(10, 5, 10, 5));
                    item.setStyle("-fx-cursor: hand; -fx-background-color: transparent;");
                    item.setOnMouseClicked(e -> {
                        currentBackendResult = result;
                        currentTestResult = null;
                        navigateTo(TEST_RESULT_DETAIL_PAGE);
                    });

                    Label bullet = new Label("•");
                    bullet.setTextFill(Color.GRAY);
                    bullet.setFont(Appearance.font(20));

                    VBox info = new VBox(4);
                    Label typeLabel = new Label(result.getReason() == null || result.getReason().isBlank() ? "Test result" : result.getReason());
                    typeLabel.setFont(Appearance.boldFont(16));
                    typeLabel.setWrapText(true);

                    Label dateLabel = new Label(localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    dateLabel.setTextFill(Color.GRAY);
                    dateLabel.setFont(Appearance.font(12));
                    dateLabel.setWrapText(true);

                    info.getChildren().addAll(typeLabel, dateLabel);

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Label arrow = new Label("›");
                    arrow.setTextFill(Color.GRAY);
                    arrow.setFont(Appearance.font(24));

                    item.getChildren().addAll(bullet, info, spacer, arrow);
                    content.getChildren().add(item);
                }
            }
        } else {
            List<TestResult> results = currentUser.getTestResults();
            results.sort(Comparator.comparing(TestResult::getLocalDate));

            if (results.isEmpty()) {
                Label emptyLabel = new Label("No test results yet.");
                emptyLabel.setPadding(new Insets(20, 0, 0, 0));
                emptyLabel.setFont(Appearance.font(16));
                emptyLabel.setWrapText(true);
                emptyLabel.setTextFill(Color.GRAY);
                content.getChildren().add(emptyLabel);
            } else {
                Month currentMonth = null;
                for (TestResult result : results) {
                    Month month = result.getLocalDate().getMonth();
                    if (currentMonth != month) {
                        currentMonth = month;
                        Label monthLabel = new Label(month.name().charAt(0) + month.name().substring(1).toLowerCase());
                        monthLabel.setFont(Appearance.boldFont(16));
                        monthLabel.setWrapText(true);
                        monthLabel.setPadding(new Insets(15, 0, 5, 0));
                        content.getChildren().add(monthLabel);
                    }

                    HBox item = new HBox(15);
                    item.setAlignment(Pos.CENTER_LEFT);
                    item.setPadding(new Insets(10, 5, 10, 5));
                    item.setStyle("-fx-cursor: hand; -fx-background-color: transparent;");
                    item.setOnMouseClicked(e -> {
                        currentTestResult = result;
                        currentBackendResult = null;
                        navigateTo(TEST_RESULT_DETAIL_PAGE);
                    });

                    Label bullet = new Label("•");
                    bullet.setTextFill(Color.GRAY);
                    bullet.setFont(Appearance.font(20));

                    VBox info = new VBox(4);
                    Label typeLabel = new Label(result.getTestType());
                    typeLabel.setFont(Appearance.boldFont(16));
                    typeLabel.setWrapText(true);

                    Label dateLabel = new Label(result.getLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    dateLabel.setTextFill(Color.GRAY);
                    dateLabel.setFont(Appearance.font(12));
                    dateLabel.setWrapText(true);

                    info.getChildren().addAll(typeLabel, dateLabel);

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Label arrow = new Label("›");
                    arrow.setTextFill(Color.GRAY);
                    arrow.setFont(Appearance.font(24));

                    item.getChildren().addAll(bullet, info, spacer, arrow);
                    content.getChildren().add(item);
                }
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== TEST RESULT DETAIL PAGE ====================
    private Node createTestResultDetailPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());
        
        //Header with back button
        HBox header = createHeader("Details", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        //if mockClinic test chosen
        if (currentClinicTest != null) {
            page.setCenter(new AppTestResults(currentClinicTest).getView());
            return page;
        }

        if (currentBackendResult != null) {
            page.setCenter(createBackendResultDetailView(currentBackendResult));
            return page;
        }

        //else use local results
        if (currentTestResult == null) return page;
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        
        // Test Type
        Label typeLabel = new Label(currentTestResult.getTestType());
        typeLabel.setFont(Appearance.boldFont(28));
        typeLabel.setWrapText(true);

        // Date
        Label dateLabel = new Label("Date: " + currentTestResult.getLocalDate().format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        dateLabel.setFont(Appearance.font(16));
        dateLabel.setTextFill(Color.GRAY);
        dateLabel.setWrapText(true);

        // Result Status
        VBox resultBox = new VBox(10);
        resultBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; -fx-border-color: rgba(7,57,60,0.12); -fx-border-radius: 10;");

        Label statusTitle = new Label("Result");
        statusTitle.setFont(Appearance.boldFont(14));
        statusTitle.setTextFill(Color.GRAY);
        statusTitle.setWrapText(true);

        Label statusValue = new Label(currentTestResult.getResult());
        statusValue.setFont(Appearance.boldFont(20));
        statusValue.setWrapText(true);
        
        // Simple color coding logic
        String res = currentTestResult.getResult().toLowerCase();
        if (res.contains("negative") || res.contains("normal")) {
            statusValue.setTextFill(Color.web(Appearance.ACCENT_HEX));
        } else if (res.contains("positive")) {
            statusValue.setTextFill(Color.RED);
        } else {
             statusValue.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        }
        
        resultBox.getChildren().addAll(statusTitle, statusValue);

        // text for meaning
        String meaningMsg;
        String nextMsg;

        if (res.contains("waiting") || res.contains("pending")) {
            meaningMsg = "Your result is still being processed by the clinic.";
            nextMsg = "Check back later. If it takes too long, contact the clinic.";
        } else if (res.contains("positive")){
            meaningMsg = "This result may require follow up and further guidance.";
            nextMsg = "Contact the clinic to discuss next steps and treatment options.";
        } else if (res.contains("negative") || res.contains("normal")) {
            meaningMsg = "Your result is within the expected or healthy range.";
            nextMsg = "No action needed unless you have symptoms or concerns.";
        } else if (res.contains("available")) {
            meaningMsg = "Your result is available in the app.";
            nextMsg = "Review it here or contact the clinic if you need clarification.";
        } else {
            meaningMsg = "Your result status is recorded in the system.";
            nextMsg = "Contact the clinic if you need more information.";
        }


        // Explanation box
        VBox meaningBox = new VBox(8);
        meaningBox.setStyle(Appearance.cardStyle());

        Label meaningTitle = new Label("What this means");
        meaningTitle.setFont(Appearance.boldFont(14));
        meaningTitle.setTextFill(Color.GRAY);
        meaningTitle.setWrapText(true);

        Label meaningText = new Label(meaningMsg);
        meaningText.setWrapText(true);

        meaningBox.getChildren().addAll(meaningTitle, meaningText);

        //guidance box
        VBox nextStepsBox = new VBox(8);
        nextStepsBox.setStyle(Appearance.cardStyle());

        Label nextTitle = new Label("What to do next");
        nextTitle.setFont(Appearance.boldFont(14));
        nextTitle.setTextFill(Color.GRAY);
        nextTitle.setWrapText(true);

        Label nextText = new Label(nextMsg);
        nextText.setWrapText(true);

        nextStepsBox.getChildren().addAll(nextTitle, nextText);

        //contact info box
        VBox contactBox = new VBox(8);
        contactBox.setStyle(Appearance.cardStyle());

        Label contactTitle = new Label("Contact");
        contactTitle.setFont(Appearance.boldFont(14));
        contactTitle.setTextFill(Color.GRAY);

        Label contactText = new Label("Mock Clinic\n+44 01234 56789");
        contactText.setWrapText(true);

        contactBox.getChildren().addAll(contactTitle, contactText);

        content.getChildren().addAll(
                typeLabel,
                dateLabel,
                resultBox,
                meaningBox,
                nextStepsBox,
                contactBox
        );

        //page scroll
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        return page;
    }

    private Node createBackendResultDetailView(BackendResult backendResult) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label typeLabel = new Label(backendResult.getReason() == null || backendResult.getReason().isBlank() ? "Test result" : backendResult.getReason());
        typeLabel.setFont(Appearance.boldFont(28));

        LocalDateTime resultDateTime = backendResult.getResultDate() != null ? backendResult.getResultDate() : backendResult.getAppointmentDate();
        String dateText = resultDateTime == null
                ? "Date: (unknown)"
                : "Date: " + resultDateTime.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));
        Label dateLabel = new Label(dateText);
        dateLabel.setFont(Appearance.font(16));
        dateLabel.setTextFill(Color.GRAY);

        String clinicName = backendResult.getClinic() != null && backendResult.getClinic().getName() != null
                ? backendResult.getClinic().getName()
                : null;
        if (clinicName != null && !clinicName.isBlank()) {
            Label clinicLabel = new Label("Clinic: " + clinicName);
            clinicLabel.setFont(Appearance.font(14));
            clinicLabel.setTextFill(Color.GRAY);
            content.getChildren().addAll(typeLabel, dateLabel, clinicLabel);
        } else {
            content.getChildren().addAll(typeLabel, dateLabel);
        }

        VBox resultBox = new VBox(10);
        resultBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; -fx-border-color: rgba(7,57,60,0.12); -fx-border-radius: 10;");

        Label statusTitle = new Label("Result");
        statusTitle.setFont(Appearance.boldFont(14));
        statusTitle.setTextFill(Color.GRAY);

        String resultText = backendResult.getResult() == null ? "" : backendResult.getResult();
        Label statusValue = new Label(resultText);
        statusValue.setFont(Appearance.boldFont(20));

        String res = resultText.toLowerCase();
        if (res.contains("negative") || res.contains("normal")) {
            statusValue.setTextFill(Color.web(Appearance.ACCENT_HEX));
        } else if (res.contains("positive")) {
            statusValue.setTextFill(Color.RED);
        } else {
            statusValue.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        }

        resultBox.getChildren().addAll(statusTitle, statusValue);

        String meaningMsg;
        String nextMsg;
        if (res.contains("waiting") || res.contains("pending")) {
            meaningMsg = "Your result is still being processed by the clinic.";
            nextMsg = "Check back later. If it takes too long, contact the clinic.";
        } else if (res.contains("positive")) {
            meaningMsg = "This result may require follow up and further guidance.";
            nextMsg = "Contact the clinic to discuss next steps and treatment options.";
        } else if (res.contains("negative") || res.contains("normal")) {
            meaningMsg = "Your result is within the expected or healthy range.";
            nextMsg = "No action needed unless you have symptoms or concerns.";
        } else {
            meaningMsg = "Your result status is recorded in the system.";
            nextMsg = "Contact the clinic if you need more information.";
        }

        VBox meaningBox = new VBox(8);
        meaningBox.setStyle(Appearance.cardStyle());

        Label meaningTitle = new Label("What this means");
        meaningTitle.setFont(Appearance.boldFont(14));
        meaningTitle.setTextFill(Color.GRAY);
        meaningTitle.setWrapText(true);

        Label meaningText = new Label(meaningMsg);
        meaningText.setWrapText(true);

        meaningBox.getChildren().addAll(meaningTitle, meaningText);

        VBox nextStepsBox = new VBox(8);
        nextStepsBox.setStyle(Appearance.cardStyle());

        Label nextTitle = new Label("What to do next");
        nextTitle.setFont(Appearance.boldFont(14));
        nextTitle.setTextFill(Color.GRAY);
        nextTitle.setWrapText(true);

        Label nextText = new Label(nextMsg);
        nextText.setWrapText(true);

        nextStepsBox.getChildren().addAll(nextTitle, nextText);

        VBox notesBox = null;
        if (backendResult.getNotes() != null && !backendResult.getNotes().isBlank()) {
            notesBox = new VBox(8);
            notesBox.setStyle(Appearance.cardStyle());
            Label notesTitle = new Label("Notes");
            notesTitle.setFont(Appearance.boldFont(14));
            notesTitle.setTextFill(Color.GRAY);
            Label notesText = new Label(backendResult.getNotes());
            notesText.setWrapText(true);
            notesBox.getChildren().addAll(notesTitle, notesText);
        }

        VBox imageBox = null;
        if (backendResult.getImages() != null && backendResult.getImages().length > 0) {
            try {
                Image img = new Image(new ByteArrayInputStream(backendResult.getImages()));
                ImageView iv = new ImageView(img);
                iv.setPreserveRatio(true);
                iv.setFitWidth(320);

                imageBox = new VBox(8);
                imageBox.setStyle(Appearance.cardStyle());
                Label imageTitle = new Label("Image");
                imageTitle.setFont(Appearance.boldFont(14));
                imageTitle.setTextFill(Color.GRAY);
                imageBox.getChildren().addAll(imageTitle, iv);
            } catch (Exception ignored) {
                imageBox = null;
            }
        }

        VBox contactBox = new VBox(8);
        contactBox.setStyle(Appearance.cardStyle());

        Label contactTitle = new Label("Contact");
        contactTitle.setFont(Appearance.boldFont(14));
        contactTitle.setTextFill(Color.GRAY);

        String contactBody;
        String contactName = clinicName != null && !clinicName.isBlank() ? clinicName : "Clinic";
        String clinicContact = backendResult.getClinic() != null ? backendResult.getClinic().getContact() : null;
        String clinicEmail = backendResult.getClinic() != null ? backendResult.getClinic().getEmail() : null;

        if ((clinicContact == null || clinicContact.isBlank()) && (clinicEmail == null || clinicEmail.isBlank())) {
            contactBody = contactName + "\nNo contact details available.";
        } else {
            StringBuilder sb = new StringBuilder(contactName);
            if (clinicContact != null && !clinicContact.isBlank()) {
                sb.append("\n").append(clinicContact);
            }
            if (clinicEmail != null && !clinicEmail.isBlank()) {
                sb.append("\n").append(clinicEmail);
            }
            contactBody = sb.toString();
        }
        Label contactText = new Label(contactBody);
        contactText.setWrapText(true);

        contactBox.getChildren().addAll(contactTitle, contactText);

        content.getChildren().add(resultBox);
        content.getChildren().add(meaningBox);
        content.getChildren().add(nextStepsBox);
        if (notesBox != null) {
            content.getChildren().add(notesBox);
        }
        if (imageBox != null) {
            content.getChildren().add(imageBox);
        }
        content.getChildren().add(contactBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        return scrollPane;
    }

    private static LocalDate backendResultLocalDate(BackendResult backendResult) {
        if (backendResult == null) {
            return LocalDate.now();
        }
        LocalDateTime d = backendResult.getResultDate() != null ? backendResult.getResultDate() : backendResult.getAppointmentDate();
        if (d == null) {
            return LocalDate.now();
        }
        return d.toLocalDate();
    }

    private static class ResultHttpClient extends BaseHttpClient {
        ResultHttpClient() {
            super();
        }

        List<BackendResult> getResultsForUser(Long userId) throws Exception {
            if (userId == null) {
                return new ArrayList<>();
            }
            return getList("/api/results/user/" + userId, BackendResult.class);
        }
    }

    private static class BackendResult {
        private Long id;
        private LocalDateTime appointmentDate;
        private LocalDateTime resultDate;
        private String notes;
        private ClinicView clinic;
        private String reason;
        private String result;
        private byte[] images;
        private String imagesContentType;
        private String imagesFileName;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public LocalDateTime getAppointmentDate() {
            return appointmentDate;
        }

        public void setAppointmentDate(LocalDateTime appointmentDate) {
            this.appointmentDate = appointmentDate;
        }

        public LocalDateTime getResultDate() {
            return resultDate;
        }

        public void setResultDate(LocalDateTime resultDate) {
            this.resultDate = resultDate;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public ClinicView getClinic() {
            return clinic;
        }

        public void setClinic(ClinicView clinic) {
            this.clinic = clinic;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getResult() {
            return result;
        }

        public void setResult(String result) {
            this.result = result;
        }

        public byte[] getImages() {
            return images;
        }

        public void setImages(byte[] images) {
            this.images = images;
        }

        public String getImagesContentType() {
            return imagesContentType;
        }

        public void setImagesContentType(String imagesContentType) {
            this.imagesContentType = imagesContentType;
        }

        public String getImagesFileName() {
            return imagesFileName;
        }

        public void setImagesFileName(String imagesFileName) {
            this.imagesFileName = imagesFileName;
        }
    }

    private static class ClinicView {
        private Long id;
        private String name;
        private String contact;
        private String email;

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

        public String getContact() {
            return contact;
        }

        public void setContact(String contact) {
            this.contact = contact;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // ==================== HELPERS ====================
    
    private HBox createHeader(String title, boolean showBack) {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setSpacing(10);
        
        if (showBack) {
            Button backBtn = createIconButton(null, "←", 24);
            backBtn.setOnAction(e -> goBack());
            header.getChildren().add(backBtn);
        }
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Appearance.boldFont(24));
        titleLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(titleLabel, spacer);
        return header;
    }
    
    private Button createIconButton(String iconName, String fallbackEmoji, int size) {
        Button btn = new Button();
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        
        Node graphic = null;
        if (iconName != null) {
            try (InputStream is = getClass().getResourceAsStream("/icons/" + iconName)) {
                if (is != null) {
                    ImageView iv = new ImageView(new Image(is));
                    iv.setFitWidth(size);
                    iv.setFitHeight(size);
                    graphic = iv;
                }
            } catch (Exception e) {
                // Ignore
            }
        }
        
        if (graphic == null) {
            Label label = new Label(fallbackEmoji);
            label.setFont(Appearance.font(size));
            graphic = label;
        }
        
        btn.setGraphic(graphic);
        return btn;
    }
    
    private Button createStyledButton(String iconName, String fallbackEmoji, String text, Color bgColor) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(12, 15, 12, 15));
        
        String hexColor = toHexString(bgColor);
        btn.setStyle("-fx-background-color: " + hexColor + "; -fx-border-color: " + Appearance.ACCENT_HEX + "; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(16) + "px;");
        
        Node graphic = null;
        if (iconName != null) {
             try (InputStream is = getClass().getResourceAsStream("/icons/" + iconName)) {
                if (is != null) {
                    ImageView iv = new ImageView(new Image(is));
                    iv.setFitWidth(20);
                    iv.setFitHeight(20);
                    graphic = iv;
                }
            } catch (Exception e) { }
        }
        if (graphic == null) {
            Label l = new Label(fallbackEmoji);
            l.setFont(Appearance.font(16));
            graphic = l;
        }
        btn.setGraphic(graphic);
        btn.setGraphicTextGap(10);
        
        return btn;
    }
    
    private HBox createListItem(String iconName, String fallbackEmoji, String text) {
        HBox item = new HBox(15);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(15, 20, 15, 20));
        item.setMaxWidth(Double.MAX_VALUE);
        item.setStyle("-fx-cursor: hand; -fx-background-color: white; -fx-border-color: rgba(7,57,60,0.08); -fx-border-width: 0 0 1 0;");
        
        Node graphic = null;
        if (iconName != null) {
             try (InputStream is = getClass().getResourceAsStream("/icons/" + iconName)) {
                if (is != null) {
                    ImageView iv = new ImageView(new Image(is));
                    iv.setFitWidth(20);
                    iv.setFitHeight(20);
                    graphic = iv;
                }
            } catch (Exception e) { }
        }
        if (graphic == null) {
            Label l = new Label(fallbackEmoji);
            l.setFont(Appearance.font(20));
            graphic = l;
        }
        
        Label textLabel = new Label(text);
        textLabel.setFont(Appearance.font(16));
        textLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label arrow = new Label("›");
        arrow.setFont(Appearance.font(24));
        arrow.setTextFill(Color.GRAY);
        arrow.setMinWidth(Region.USE_PREF_SIZE);
        arrow.setMaxWidth(Region.USE_PREF_SIZE);
        
        item.getChildren().addAll(graphic, textLabel, arrow);
        return item;
    }
    
    private Region createDivider() {
        Region div = new Region();
        div.setStyle(Appearance.dividerStyle());
        div.setPrefHeight(1);
        return div;
    }
    
    private Node createBottomNavigation() {
        HBox nav = new HBox();
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(10));
        nav.setStyle(Appearance.navStyle());

        Button bookingsBtn = createNavButton("calendar.png", "📅", "Results");
        bookingsBtn.setOnAction(e -> navigateTo(BOOKINGS_AND_RESULTS_PAGE));
        
        Button homeBtn = createNavButton("home.png", "🏠", "Home");
        homeBtn.setOnAction(e -> navigateTo(WELCOME_PAGE));
        
        Button searchBtn = createNavButton("search.png", "🔍", "Search");
        searchBtn.setOnAction(e -> navigateTo(SEARCH_PAGE));

        Button settingsBtn = createNavButton("menu.png", "☰", "Settings");
        settingsBtn.setOnAction(e -> navigateTo(SETTINGS_PAGE));

        Region s1 = new Region(); HBox.setHgrow(s1, Priority.ALWAYS);
        Region s2 = new Region(); HBox.setHgrow(s2, Priority.ALWAYS);
        Region s3 = new Region(); HBox.setHgrow(s3, Priority.ALWAYS);
        
        nav.getChildren().addAll(bookingsBtn, s1, homeBtn, s2, searchBtn, s3, settingsBtn);
        return nav;
    }
    
    private Button createNavButton(String iconName, String fallbackEmoji, String text) {
        Button btn = new Button();
        btn.setContentDisplay(ContentDisplay.TOP);
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        
        Node graphic = null;
        if (iconName != null) {
             try (InputStream is = getClass().getResourceAsStream("/icons/" + iconName)) {
                if (is != null) {
                    ImageView iv = new ImageView(new Image(is));
                    iv.setFitWidth(24);
                    iv.setFitHeight(24);
                    graphic = iv;
                }
            } catch (Exception e) { }
        }
        if (graphic == null) {
            Label l = new Label(fallbackEmoji);
            l.setFont(Appearance.font(24));
            graphic = l;
        }
        
        btn.setGraphic(graphic);
        btn.setText(text);
        btn.setFont(Appearance.font(10));
        btn.setTextFill(Color.web(Appearance.PRIMARY_HEX));
        return btn;
    }
    
    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }

    private void initializeNotificationsFromAppointments() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM HH:mm");
        for (Appointment appt : currentUser.getAppointments()) {
            String content = "You have an appointment: " + appt.getTitle() + " at " + appt.getLocation() + " on " + appt.getDateTime().format(formatter);
            notifications.add(new Notification("Appointment Reminder", content, "Upcoming"));
        }
    }
}
