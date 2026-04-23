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
import java.time.temporal.ChronoUnit;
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
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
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
    private static final String PIN_SECURITY_PAGE = "pinSecurity";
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

    private static final String HOME_BG_HEX = "#F7F7F4";
    private static final String HOME_TEXT_HEX = "#111214";
    private static final String HOME_MUTED_HEX = "#707789";
    private static final String HOME_GREEN_HEX = "#1bb353";
    private static final String HOME_GREEN_DARK_HEX = "#0F7D38";
    private static final String HOME_GREEN_FILL_HEX = "#EEF9F0";
    private static final String HOME_BORDER_HEX = "#E8E8E5";
    private static final String HOME_RED_HEX = "#E3342F";
    private static final int PHONE_VIEWPORT_WIDTH = 405;
    private static final int PHONE_VIEWPORT_HEIGHT = 800;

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
        
        Scene scene = new Scene(rootLayout, PHONE_VIEWPORT_WIDTH, PHONE_VIEWPORT_HEIGHT);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setMinWidth(PHONE_VIEWPORT_WIDTH);
        stage.setMinHeight(PHONE_VIEWPORT_HEIGHT);
        stage.setMaxWidth(PHONE_VIEWPORT_WIDTH);
        stage.setMaxHeight(PHONE_VIEWPORT_HEIGHT);
        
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
            case PIN_SECURITY_PAGE:
                page = createPinSecurityPage();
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
            if (rootLayout != null) {
                rootLayout.setBottom(createBottomNavigation());
            }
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
        
        VBox list = new VBox(14);
        list.setPadding(new Insets(8, 18, 24, 18));
        
        // Notifications from list
        for (int i = 0; i < notifications.size(); i++) {
            list.getChildren().add(createNotificationView(notifications.get(i)));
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
        VBox item = new VBox(10);
        item.setPadding(new Insets(20));
        item.setStyle(
                "-fx-cursor: hand;" +
                "-fx-background-color: " + (!notification.getOpenStatus() ? "#F2FAF4" : "white") + ";" +
                "-fx-border-color: " + HOME_BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;"
        );
        
        item.setOnMouseClicked(e -> {
            if (!notification.getOpenStatus()) {
                notification.setOpened(true);
                navigateTo(NOTIFICATIONS_PAGE); // Refresh to show read status
            }
        });
        
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.setMaxWidth(Double.MAX_VALUE);

        StackPane iconBox = new StackPane(createHomeLineIcon("bell", Color.web(HOME_GREEN_HEX), 20));
        iconBox.setMinSize(42, 42);
        iconBox.setPrefSize(42, 42);
        iconBox.setStyle("-fx-background-color: " + (!notification.getOpenStatus() ? "#EAF8EE" : "#F3F4F6") + "; -fx-background-radius: 14;");
        
        Label titleLabel = new Label(notification.displayTitle(notificationStyle));
        titleLabel.setFont(Appearance.boldFont(17));
        titleLabel.setTextFill(Color.web(HOME_TEXT_HEX));
        titleLabel.setWrapText(true);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label timeLabel = new Label(notification.getTime());
        timeLabel.setFont(Appearance.font(13));
        timeLabel.setTextFill(Color.web(HOME_MUTED_HEX));
        timeLabel.setMinWidth(Region.USE_PREF_SIZE);
        timeLabel.setMaxWidth(Region.USE_PREF_SIZE);
        
        topRow.getChildren().addAll(iconBox, titleLabel, spacer, timeLabel);
        
        Label msgLabel = new Label(notification.displayContents(notificationStyle));
        msgLabel.setFont(Appearance.font(16));
        msgLabel.setTextFill(Color.web(HOME_MUTED_HEX));
        msgLabel.setWrapText(true);
        
        item.getChildren().addAll(topRow, msgLabel);
        return item;
    }

    // ==================== WELCOME PAGE ====================
    private Node createWelcomePage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: " + HOME_BG_HEX + ";");

        VBox content = new VBox(22);
        content.setPadding(new Insets(14, 22, 28, 22));
        content.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox(12);
        header.setAlignment(Pos.TOP_LEFT);
        header.setMaxWidth(Double.MAX_VALUE);

        VBox greeting = new VBox(4);
        greeting.setAlignment(Pos.CENTER_LEFT);
        Label greetingLabel = new Label(getTimeOfDayGreeting() + ",");
        greetingLabel.setFont(Appearance.font(19));
        greetingLabel.setTextFill(Color.web(HOME_MUTED_HEX));

        Label nameLabel = new Label(getHomeDisplayName());
        nameLabel.setFont(javafx.scene.text.Font.font("Arial", FontWeight.BLACK, Appearance.scaledSize(42)));
        nameLabel.setTextFill(Color.web(HOME_TEXT_HEX));
        nameLabel.setWrapText(true);
        nameLabel.setLineSpacing(-6);
        nameLabel.setMaxWidth(210);
        greeting.getChildren().addAll(greetingLabel, nameLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button notifBtn = createHomeCircleButton("bell", "Notifications");
        notifBtn.setOnAction(e -> navigateTo(NOTIFICATIONS_PAGE));

        Button profileBtn = createHomeCircleButton("profile", "Profile");
        profileBtn.setOnAction(e -> navigateTo(PROFILE_PAGE));

        HBox headerActions = new HBox(10, notifBtn, profileBtn);
        headerActions.setAlignment(Pos.TOP_RIGHT);
        header.getChildren().addAll(greeting, headerSpacer, headerActions);
        content.getChildren().add(header);

        content.getChildren().add(createHomeWelcomePanel());

        HBox actionRow1 = new HBox(10);
        actionRow1.setMaxWidth(Double.MAX_VALUE);
        Node bookTile = createHomeActionTile("calendar.png", "calendar", "Book\nAppointment", true, () -> navigateTo(BOOK_APPOINTMENT_PAGE));
        Node kitTile = createHomeActionTile("medicine-kit.png", "kit", "Order\nTest Kit", false, () -> navigateTo(HOME_TEST_KIT_PAGE));
        HBox.setHgrow(bookTile, Priority.ALWAYS);
        HBox.setHgrow(kitTile, Priority.ALWAYS);
        actionRow1.getChildren().addAll(bookTile, kitTile);

        HBox actionRow2 = new HBox(10);
        actionRow2.setMaxWidth(Double.MAX_VALUE);
        Node resultsTile = createHomeActionTile("file.png", "document", "My Results", false, () -> navigateTo(TEST_RESULTS_PAGE));
        Node appointmentsTile = createHomeActionTile("bell.png", "bell", "My\nAppointments", false, () -> navigateTo(MY_APPOINTMENTS_PAGE));
        HBox.setHgrow(resultsTile, Priority.ALWAYS);
        HBox.setHgrow(appointmentsTile, Priority.ALWAYS);
        actionRow2.getChildren().addAll(resultsTile, appointmentsTile);

        VBox actionGrid = new VBox(10, actionRow1, actionRow2);
        content.getChildren().add(actionGrid);

        HBox forYouHeader = new HBox(10);
        forYouHeader.setAlignment(Pos.CENTER_LEFT);
        Label articlesTitle = new Label("For you");
        articlesTitle.setFont(javafx.scene.text.Font.font("Arial", FontWeight.BLACK, Appearance.scaledSize(27)));
        articlesTitle.setTextFill(Color.web(HOME_TEXT_HEX));
        Region articlesSpacer = new Region();
        HBox.setHgrow(articlesSpacer, Priority.ALWAYS);
        Button seeAllBtn = new Button("See all →");
        seeAllBtn.setFont(Appearance.boldFont(16));
        seeAllBtn.setTextFill(Color.web(HOME_GREEN_HEX));
        seeAllBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
        seeAllBtn.setOnAction(e -> navigateTo(ALL_ARTICLES_PAGE));
        forYouHeader.getChildren().addAll(articlesTitle, articlesSpacer, seeAllBtn);
        content.getChildren().add(forYouHeader);

        List<Article> personalisedArticles = getPersonalisedArticles();
        if (personalisedArticles.isEmpty()) {
            personalisedArticles = ArticleLibrary.getAllArticles();
        }

        int limit = Math.min(2, personalisedArticles.size());
        for (int i = 0; i < limit; i++) {
            content.getChildren().add(createHomeArticleItem(personalisedArticles.get(i)));
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: " + HOME_BG_HEX + "; -fx-background: " + HOME_BG_HEX + "; -fx-padding: 0;");
        page.setCenter(scrollPane);
        
        return page;
    }

    private String getTimeOfDayGreeting() {
        int hour = LocalDateTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        if (hour < 18) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    private String getHomeDisplayName() {
        String firstName = tokenManager.getUserFirstName();
        String lastName = tokenManager.getUserLastName();
        String fullName;
        if (firstName != null && !firstName.isBlank()) {
            fullName = firstName.trim();
            if (lastName != null && !lastName.isBlank()) {
                fullName += " " + lastName.trim();
            }
        } else if (currentUser.getName() != null && !currentUser.getName().isBlank()) {
            fullName = currentUser.getName().trim();
        } else {
            fullName = "Random User";
        }

        String[] parts = fullName.split("\\s+", 2);
        if (parts.length == 2) {
            return parts[0] + "\n" + parts[1];
        }
        return fullName;
    }

    private Node createHomeWelcomePanel() {
        HBox panel = new HBox(16);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(22, 20, 22, 20));
        panel.setMinHeight(104);
        panel.setMaxWidth(Double.MAX_VALUE);
        panel.setStyle(
                "-fx-background-color: " + HOME_GREEN_FILL_HEX + ";" +
                "-fx-border-color: #C2EDCD;" +
                "-fx-border-width: 1;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;"
        );

        StackPane logo = createPineIcon();

        VBox copy = new VBox(8);
        copy.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Welcome to Pinecone");
        title.setFont(Appearance.boldFont(20));
        title.setTextFill(Color.web(HOME_GREEN_HEX));

        Label body = new Label("Add your details in Profile to unlock\npersonalised health advice.");
        body.setFont(Appearance.font(14));
        body.setLineSpacing(4);
        body.setTextFill(Color.web(HOME_MUTED_HEX));
        body.setWrapText(true);

        copy.getChildren().addAll(title, body);
        HBox.setHgrow(copy, Priority.ALWAYS);
        panel.getChildren().addAll(logo, copy);
        return panel;
    }

    private Node createHomeActionTile(String iconName, String fallbackIconType, String title, boolean primary, Runnable action) {
        VBox tile = new VBox();
        tile.setAlignment(Pos.TOP_LEFT);
        tile.setPadding(new Insets(22, 24, 20, 24));
        tile.setMinHeight(128);
        tile.setPrefHeight(128);
        tile.setMaxHeight(128);
        tile.setMinWidth(0);
        tile.setPrefWidth(0);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setStyle(
                "-fx-cursor: hand;" +
                "-fx-background-color: " + (primary ? HOME_GREEN_HEX : "white") + ";" +
                "-fx-border-color: " + (primary ? HOME_GREEN_HEX : HOME_BORDER_HEX) + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;"
        );
        tile.setOnMouseClicked(e -> action.run());

        Color iconColor = primary ? Color.web(HOME_TEXT_HEX) : Color.web(HOME_GREEN_HEX);
        Label text = new Label(title);
        text.setFont(Appearance.boldFont(15));
        text.setTextFill(Color.web(HOME_TEXT_HEX));
        text.setWrapText(true);
        text.setLineSpacing(2);
        text.setMaxWidth(Double.MAX_VALUE);

        Node icon = createHomeTileIcon(iconName, fallbackIconType, iconColor, 25);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        tile.getChildren().addAll(icon, spacer, text);
        return tile;
    }

    private Node createHomeTileIcon(String iconName, String fallbackIconType, Color tintColor, double size) {
        if (iconName != null) {
            try (InputStream is = getClass().getResourceAsStream("/icons/" + iconName)) {
                if (is != null) {
                    ImageView iv = new ImageView(new Image(is));
                    iv.setFitWidth(size);
                    iv.setFitHeight(size);
                    iv.setPreserveRatio(true);
                    if (tintColor != null) {
                        iv.setEffect(new Blend(
                                BlendMode.SRC_ATOP,
                                null,
                                new ColorInput(0, 0, size, size, tintColor)
                        ));
                    }
                    return iv;
                }
            } catch (Exception ignored) {
            }
        }
        return createHomeLineIcon(fallbackIconType, tintColor, size);
    }

    private Node createHomeArticleItem(Article article) {
        return createArticleItem(article);
    }

    private String cleanHomeArticleTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Untitled";
        }
        return title.replaceFirst("\\s*\\(Entry \\d+\\)$", "");
    }

    private String ellipsize(String text, int maxChars) {
        if (text == null || text.isBlank() || text.length() <= maxChars) {
            return text == null ? "" : text;
        }
        return text.substring(0, Math.max(0, maxChars - 3)).trim() + "...";
    }

    private String getArticleAgeLabel(Article article) {
        LocalDateTime date = article.getPublishedAt() != null ? article.getPublishedAt() : article.getCreatedAt();
        if (date == null) {
            return "";
        }
        long weeks = Math.max(1, ChronoUnit.WEEKS.between(date.toLocalDate(), LocalDate.now()));
        return weeks + "w";
    }

    private Button createHomeCircleButton(String iconType, String tooltip) {
        Button button = new Button();
        button.setMinSize(50, 50);
        button.setPrefSize(50, 50);
        button.setMaxSize(50, 50);
        button.setTooltip(new Tooltip(tooltip));
        button.setGraphic(createTopRightHomeIcon(iconType, 22));
        button.setStyle(
                "-fx-background-color: #F7F7F5;" +
                "-fx-border-color: #E0E0DD;" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private Node createTopRightHomeIcon(String iconType, double size) {
        String iconName = switch (iconType) {
            case "bell" -> "bell.png";
            case "profile" -> "profile.png";
            default -> null;
        };
        if (iconName != null) {
            return createTintedPngIcon(iconName, Color.web("#727888"), size);
        }
        return createHomeLineIcon(iconType, Color.web("#727888"), size);
    }

    private StackPane createPineIcon() {
        StackPane box = new StackPane();
        box.setMinSize(52, 52);
        box.setPrefSize(52, 52);
        box.setMaxSize(52, 52);
        box.setStyle("-fx-background-color: #DDF3E3; -fx-background-radius: 14;");

        Node graphic = null;
        try (InputStream is = getClass().getResourceAsStream("/icons/pinecone.png")) {
            if (is != null) {
                ImageView iv = new ImageView(new Image(is));
                iv.setFitWidth(28);
                iv.setFitHeight(36);
                iv.setPreserveRatio(true);
                graphic = iv;
            }
        } catch (Exception e) {
            // Ignore and use fallback.
        }

        if (graphic == null) {
            StackPane tree = new StackPane();
            tree.setMinSize(34, 42);
            tree.setPrefSize(34, 42);
            Rectangle trunk = new Rectangle(6, 16, Color.web(HOME_GREEN_DARK_HEX));
            trunk.setArcWidth(4);
            trunk.setArcHeight(4);
            StackPane.setAlignment(trunk, Pos.BOTTOM_CENTER);

            Circle c1 = new Circle(8, Color.web("#39AD59"));
            Circle c2 = new Circle(8, Color.web("#39AD59"));
            Circle c3 = new Circle(9, Color.web("#43BC63"));
            Circle c4 = new Circle(8, Color.web("#2FA84F"));
            Circle c5 = new Circle(7, Color.web("#2FA84F"));
            StackPane.setMargin(c1, new Insets(0, 14, 18, 0));
            StackPane.setMargin(c2, new Insets(0, 0, 18, 14));
            StackPane.setMargin(c3, new Insets(0, 0, 28, 0));
            StackPane.setMargin(c4, new Insets(10, 16, 6, 0));
            StackPane.setMargin(c5, new Insets(12, 0, 4, 16));
            tree.getChildren().addAll(trunk, c1, c2, c3, c4, c5);
            graphic = tree;
        }

        box.getChildren().add(graphic);
        return box;
    }

    private Node createHomeLineIcon(String type, Color color, double size) {
        StackPane box = new StackPane();
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);

        if ("search".equals(type)) {
            Pane drawing = new Pane();
            drawing.setMinSize(size, size);
            drawing.setPrefSize(size, size);
            drawing.setMaxSize(size, size);
            Circle lens = new Circle(size * 0.43, size * 0.43, size * 0.26);
            lens.setFill(Color.TRANSPARENT);
            lens.setStroke(color);
            lens.setStrokeWidth(size / 11.0);
            Line handle = new Line(size * 0.64, size * 0.64, size * 0.86, size * 0.86);
            handle.setStroke(color);
            handle.setStrokeWidth(size / 11.0);
            handle.setStrokeLineCap(StrokeLineCap.ROUND);
            drawing.getChildren().addAll(lens, handle);
            box.getChildren().add(drawing);
            return box;
        }

        if ("profile".equals(type)) {
            Circle head = new Circle(size * 0.16, color);
            StackPane.setMargin(head, new Insets(0, 0, size * 0.28, 0));
            SVGPath shoulders = createSvgPath("M6 20 C7 15 17 15 18 20 Z", color, color, size);
            box.getChildren().addAll(head, shoulders);
            return box;
        }

        String path;
        boolean filled = false;
        switch (type) {
            case "calendar":
                path = "M7 3 V6 M17 3 V6 M4 8 H20 M5 5 H19 V21 H5 Z";
                break;
            case "kit":
                path = "M9 7 V5 H15 V7 M5 7 H19 V20 H5 Z M12 11 V16 M9.5 13.5 H14.5";
                break;
            case "document":
                path = "M6 3 H14 L19 8 V21 H6 Z M14 3 V8 H19 M9 13 H15 M9 17 H13";
                break;
            case "bell":
                path = "M12 22 C13 22 14 21 14 20 H10 C10 21 11 22 12 22 M6 17 H18 L16 15 V11 C16 8 14 7 12 7 C10 7 8 8 8 11 V15 Z M12 5 V7";
                break;
            case "home":
                path = "M3 11 L12 3 L21 11 V21 H15 V15 H9 V21 H3 Z";
                filled = true;
                break;
            case "download":
                path = "M12 4 V16 M8 12 L12 16 L16 12 M5 20 H19";
                break;
            case "lock":
                path = "M8 11 V8 C8 5.8 9.8 4 12 4 C14.2 4 16 5.8 16 8 V11 M7 11 H17 V20 H7 Z";
                break;
            case "logout":
                path = "M10 5 H6 V19 H10 M14 8 L18 12 L14 16 M18 12 H9";
                break;
            case "shield":
                path = "M12 3 L19 6 V11 C19 16 16 19 12 21 C8 19 5 16 5 11 V6 Z M9 12 L11 14 L15 10";
                break;
            case "settings":
                Label gear = new Label("⚙");
                gear.setFont(Appearance.font(size * 0.95));
                gear.setTextFill(color);
                box.getChildren().add(gear);
                return box;
            default:
                path = "M4 4 H20 V20 H4 Z";
        }

        SVGPath icon = createSvgPath(path, filled ? color : Color.TRANSPARENT, color, size);
        box.getChildren().add(icon);
        return box;
    }

    private SVGPath createSvgPath(String path, Color fill, Color stroke, double size) {
        SVGPath svg = new SVGPath();
        svg.setContent(path);
        svg.setFill(fill);
        svg.setStroke(stroke);
        svg.setStrokeWidth(2.2);
        svg.setStrokeLineCap(StrokeLineCap.ROUND);
        svg.setStrokeLineJoin(StrokeLineJoin.ROUND);
        double scale = size / 24.0;
        svg.setScaleX(scale);
        svg.setScaleY(scale);
        return svg;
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
        HBox panel = new HBox(16);
        panel.setAlignment(Pos.TOP_LEFT);
        panel.setPadding(new Insets(20));
        panel.setMaxWidth(Double.MAX_VALUE);
        panel.setMinHeight(158);
        panel.setPrefHeight(158);
        panel.setStyle(
                "-fx-background-color: white;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: rgba(7,57,60,0.12);" +
                "-fx-border-radius: 18;" +
                "-fx-background-radius: 18;"
        );
        panel.setOnMouseClicked(e -> {
            currentArticle = article;
            navigateTo(ARTICLE_DETAIL_PAGE);
        });

        ImageView thumb = loadArticleImage(article.getImagePath(), 80, 80);

        HBox header = new HBox(12);
        header.setAlignment(Pos.TOP_LEFT);
        header.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(ellipsize(cleanHomeArticleTitle(article.getTitle()), 42));
        title.setFont(Appearance.boldFont(19));
        title.setTextFill(Color.web(HOME_TEXT_HEX));
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setMaxHeight(54);
        title.setTextOverrun(OverrunStyle.ELLIPSIS);
        HBox.setHgrow(title, Priority.ALWAYS);

        Label ageLabel = new Label(getArticleAgeLabel(article));
        ageLabel.setFont(Appearance.font(14));
        ageLabel.setTextFill(Color.web(HOME_MUTED_HEX));
        ageLabel.setMinWidth(Region.USE_PREF_SIZE);
        ageLabel.setMaxWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(title, spacer, ageLabel);

        Label desc = new Label(article.getShortDescription());
        desc.setFont(Appearance.font(17));
        desc.setTextFill(Color.web(HOME_MUTED_HEX));
        desc.setWrapText(true);
        desc.setMaxWidth(Double.MAX_VALUE);
        desc.setPrefWidth(0);
        desc.setText(ellipsize(desc.getText(), 54));
        desc.setMaxHeight(54);
        desc.setTextOverrun(OverrunStyle.ELLIPSIS);

        Label readType = new Label(article.getReadType() == null || article.getReadType().isBlank() ? "Short Read" : article.getReadType());
        readType.setFont(Appearance.boldFont(13));
        readType.setTextFill(Color.web(HOME_MUTED_HEX));
        readType.setPadding(new Insets(4, 14, 4, 14));
        readType.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 999;");

        VBox textCol = new VBox(10);
        textCol.setAlignment(Pos.TOP_LEFT);
        textCol.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(textCol, Priority.ALWAYS);
        textCol.getChildren().addAll(header, desc, readType);

        panel.getChildren().addAll(thumb, textCol);

        return panel;
    }

    private ImageView loadArticleImage(String imagePath, double width, double height) {
        ImageView iv = new ImageView();
        iv.setFitWidth(width);
        iv.setFitHeight(height);
        iv.setPreserveRatio(false);
        iv.setSmooth(true);
        try {
            if (imagePath != null && !imagePath.isBlank()) {
                Image img = new Image(Config.BACKEND_URL + imagePath, true);
                iv.setImage(img);
            } else {
                try (InputStream fallbackStream = PineconeUI.class.getResourceAsStream("/images/SPOILER_1773330052238.png")) {
                    if (fallbackStream != null) {
                        iv.setImage(new Image(fallbackStream));
                    }
                }
            }
        } catch (Exception ignored) {
            try (InputStream fallbackStream = PineconeUI.class.getResourceAsStream("/images/SPOILER_1773330052238.png")) {
                if (fallbackStream != null) {
                    iv.setImage(new Image(fallbackStream));
                }
            } catch (IOException ignoredToo) {
            }
        }
        iv.setStyle("-fx-background-radius: 18;");
        if (width > 0 && height > 0) {
            Rectangle clip = new Rectangle(width, height);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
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
        return text.trim().split("\\s+").length + " words";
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

        VBox content = new VBox();
        content.setPadding(new Insets(8, 18, 24, 18));
        content.getChildren().add(createActionListCard(
                createActionListItem("profile", "Profile", "Personal details", true, () -> navigateTo(PROFILE_PAGE)),
                createActionListItem("settings", "Appearance", "Text size and display", true, () -> navigateTo(APPEARANCE_PAGE)),
                createActionListItem("bell", "Notifications", "Notification preferences", true, () -> navigateTo(NOTIF_SETTINGS_PAGE)),
                createActionListItem("lock", "Pin Security", "Protect result downloads", true, () -> navigateTo(PIN_SECURITY_PAGE)),
                createActionListItem("document", "My Data", "Download or delete saved data", true, () -> navigateTo(MY_DATA_PAGE)),
                createActionListItem("logout", "Logout", "Sign out of your account", true, this::handleLogout)
        ));
        
        ScrollPane scrollPane = new ScrollPane(content);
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

        VBox content = new VBox(22);
        content.setPadding(new Insets(8, 18, 24, 18));

        // View section
        Label viewTitle = createSectionTitle("View your stored data");
        Label viewDesc = createSectionBody("See the appointments and home test kit orders saved to your account.");

        Button viewButton = new Button("View my stored data");
        viewButton.setMaxWidth(Double.MAX_VALUE);
        viewButton.setMinHeight(58);
        viewButton.setStyle(createOutlineActionButtonStyle(HOME_GREEN_HEX, false));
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
        Label downloadTitle = createSectionTitle("Download your stored data");
        Label downloadDesc = createSectionBody("Download a copy of your saved appointments and home test kit orders.");

        Button downloadButton = new Button("Download my stored data");
        downloadButton.setMaxWidth(Double.MAX_VALUE);
        downloadButton.setMinHeight(58);
        downloadButton.setStyle(createOutlineActionButtonStyle(HOME_GREEN_HEX, false));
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
        Label deleteTitle = createSectionTitle("Delete your stored data");
        Label description = createSectionBody(
                "You can delete all appointments and home test kit orders stored for your account.\n" +
                "Your login and account details will remain, but this action cannot be undone."
        );

        Button deleteButton = new Button("Delete all my stored data");
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMinHeight(58);
        deleteButton.setStyle(createOutlineActionButtonStyle(HOME_RED_HEX, true));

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
        Label explanationTitle = createSectionTitle("How we use your data");
        Label dataExplanation = createSectionBody(
                "We collect a small amount of personal information to help tailor your experience within the app. This includes your name, age, sex, and sexual orientation. We use this information to personalise the articles and guidance shown on your home page, helping ensure the content you see is relevant and appropriate for you.\n" +
                "Your data is stored securely in a protected database and is only accessible to authorised systems. We do not sell your information or use it for advertising purposes. If you choose to book an appointment with a clinic through the app, relevant details you have provided may be shared with that clinic to support your care. You can request to delete your data at any time within the app settings."
        );

        VBox viewCard = createSurfaceCard(28);
        viewCard.getChildren().addAll(viewTitle, viewDesc, viewButton);
        VBox downloadCard = createSurfaceCard(28);
        downloadCard.getChildren().addAll(downloadTitle, downloadDesc, downloadButton);
        VBox deleteCard = createSurfaceCard(28);
        deleteCard.getChildren().addAll(deleteTitle, description, deleteButton);
        VBox infoCard = createSurfaceCard(28);
        infoCard.getChildren().addAll(explanationTitle, dataExplanation);

        content.getChildren().addAll(viewCard, downloadCard, deleteCard, infoCard);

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

        HBox header = createHeader("Profile", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        VBox content = new VBox(22);
        content.setPadding(new Insets(8, 18, 24, 18));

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

        VBox identityCard = createSurfaceCard(28);
        identityCard.setSpacing(22);

        Label infoNameTitle = new Label("Name");
        infoNameTitle.setFont(Appearance.font(20));
        infoNameTitle.setTextFill(Color.web(HOME_MUTED_HEX));
        Label infoNameValue = new Label(getCurrentDisplayName());
        infoNameValue.setFont(Appearance.boldFont(16));
        infoNameValue.setTextFill(Color.web(HOME_TEXT_HEX));
        infoNameValue.setWrapText(true);

        Label infoEmailTitle = new Label("Email");
        infoEmailTitle.setFont(Appearance.font(20));
        infoEmailTitle.setTextFill(Color.web(HOME_MUTED_HEX));
        Label infoEmailValue = new Label(getCurrentDisplayEmail());
        infoEmailValue.setFont(Appearance.boldFont(16));
        infoEmailValue.setTextFill(Color.web(HOME_TEXT_HEX));
        infoEmailValue.setWrapText(true);

        VBox nameBlock = new VBox(8, infoNameTitle, infoNameValue);
        VBox emailBlock = new VBox(8, infoEmailTitle, infoEmailValue);
        identityCard.getChildren().addAll(nameBlock, emailBlock);

        Label adviceTitle = new Label("PERSONALISED ADVICE");
        adviceTitle.setFont(Appearance.boldFont(16));
        adviceTitle.setTextFill(Color.web(HOME_MUTED_HEX));

        Label adviceBody = new Label("Your age, sex and sexual orientation are only used inside this app to tailor advice. They are never shared.");
        adviceBody.setFont(Appearance.font(17));
        adviceBody.setTextFill(Color.web(HOME_MUTED_HEX));
        adviceBody.setWrapText(true);
        adviceBody.setLineSpacing(4);

        VBox formCard = createSurfaceCard(28);
        formCard.setSpacing(16);

        Label ageLabel = new Label("Age");
        ageLabel.setFont(Appearance.boldFont(16));
        ageLabel.setTextFill(Color.web(HOME_MUTED_HEX));
        TextField ageField = new TextField();
        if (currentUser.getAge() > 0) {
            ageField.setText(String.valueOf(currentUser.getAge()));
        }
        ageField.setPromptText("18");
        ageField.setPrefWidth(120);
        ageField.setMinHeight(52);
        ageField.setPrefHeight(52);
        ageField.setStyle(createFilledInputStyle());
        VBox ageGroup = new VBox(6, ageLabel, ageField);

        Label sexLabel = new Label("Sex");
        sexLabel.setFont(Appearance.boldFont(16));
        sexLabel.setTextFill(Color.web(HOME_MUTED_HEX));
        ComboBox<String> sexCombo = new ComboBox<>();
        sexCombo.getItems().addAll("Female", "Male", "Intersex", "Prefer not to say");
        if (currentUser.getSex() != null && !currentUser.getSex().isEmpty()) {
            sexCombo.setValue(currentUser.getSex());
        }
        sexCombo.setMaxWidth(Double.MAX_VALUE);
        sexCombo.setMinHeight(56);
        sexCombo.setPrefHeight(56);
        sexCombo.setStyle(createOutlinedInputStyle());
        VBox sexGroup = new VBox(6, sexLabel, sexCombo);

        Label orientationLabel = new Label("Sexual orientation");
        orientationLabel.setFont(Appearance.boldFont(16));
        orientationLabel.setTextFill(Color.web(HOME_MUTED_HEX));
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
        orientationCombo.setMinHeight(56);
        orientationCombo.setPrefHeight(56);
        orientationCombo.setStyle(createOutlinedInputStyle());
        VBox orientationGroup = new VBox(6, orientationLabel, orientationCombo);

        Button saveDetailsButton = new Button("Save details");
        saveDetailsButton.setMaxWidth(Double.MAX_VALUE);
        saveDetailsButton.setMinHeight(62);
        saveDetailsButton.setPrefHeight(62);
        saveDetailsButton.setStyle(
                "-fx-background-color: " + HOME_GREEN_HEX + ";" +
                "-fx-text-fill: " + HOME_TEXT_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(17) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 999;"
        );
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

        formCard.getChildren().addAll(
                ageGroup,
                sexGroup,
                orientationGroup,
                saveDetailsButton
        );

        content.getChildren().addAll(identityCard, adviceTitle, adviceBody, formCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(Appearance.scrollPaneStyle());
        page.setCenter(scrollPane);
        
        return page;
    }

    private Node createPinSecurityPage() {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        HBox header = createHeader("PIN Security", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        page.setTop(header);

        PinManager pinManager = PinManager.getInstance();

        VBox content = new VBox();
        content.setPadding(new Insets(8, 18, 24, 18));

        VBox card = createSurfaceCard(28);
        card.setSpacing(22);

        HBox statusRow = new HBox(16);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        StackPane statusIcon = new StackPane(createHomeLineIcon("lock", Color.web(HOME_GREEN_HEX), 24));
        statusIcon.setMinSize(56, 56);
        statusIcon.setPrefSize(56, 56);
        statusIcon.setMaxSize(56, 56);
        statusIcon.setStyle("-fx-background-color: #EFFAF2; -fx-background-radius: 16;");

        VBox statusText = new VBox(4);
        Label statusTitle = new Label(pinManager.isPinSet() ? "PIN is active" : "PIN is inactive");
        statusTitle.setFont(Appearance.boldFont(18));
        statusTitle.setTextFill(Color.web(HOME_TEXT_HEX));
        Label statusBody = new Label(pinManager.isPinSet() ? "Protects result downloads" : "Add a 4-digit code for extra security");
        statusBody.setFont(Appearance.font(16));
        statusBody.setTextFill(Color.web(HOME_MUTED_HEX));
        statusText.getChildren().addAll(statusTitle, statusBody);
        statusRow.getChildren().addAll(statusIcon, statusText);

        Button changePinBtn = createOutlineActionButton(pinManager.isPinSet() ? "Change PIN" : "Set Up PIN", HOME_GREEN_HEX, false);
        changePinBtn.setOnAction(e -> showSetupPinDialog());

        card.getChildren().addAll(statusRow, changePinBtn);

        if (pinManager.isPinSet()) {
            Button removePinBtn = createOutlineActionButton("Remove PIN", HOME_RED_HEX, true);
            removePinBtn.setOnAction(e -> {
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Remove PIN");
                confirmAlert.setHeaderText("Are you sure?");
                confirmAlert.setContentText("This will remove your PIN security. You can set it up again later.");
                confirmAlert.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        pinManager.clearPin();
                        navigateTo(PIN_SECURITY_PAGE);
                    }
                });
            });
            card.getChildren().add(removePinBtn);
        }

        content.getChildren().add(card);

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

        VBox content = new VBox(22);
        content.setPadding(new Insets(8, 18, 24, 18));

        Label neutralIntro = createSectionBody("Choose how explicit Pinecone notifications should be on your device.");

        RadioButton neutralToggle = createCircularOptionToggle("Neutral notifications", false);

        //Custom notification settings
        CustomSettings.Store store = new CustomSettings.Store();
        CustomSettings.Formatter formatter = new CustomSettings.Formatter();
        CustomSettings settings = store.load();

        Label intro = createSectionBody("Customise notification titles and messages.");
        RadioButton customToggle = createCircularOptionToggle("Custom notifications", false);

        Runnable updateToggleStyle = () -> {
            setCircularOptionToggleStyle(customToggle, customToggle.isSelected());
        };
        updateToggleStyle.run();

        Label typeLabel = createFieldLabel("Notification type");

        ComboBox<CustomSettings.NotificationType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(CustomSettings.NotificationType.values());
        typeCombo.setMaxWidth(Double.MAX_VALUE);
        typeCombo.setMinHeight(56);
        typeCombo.setPrefHeight(56);
        typeCombo.setStyle(createOutlinedInputStyle());

        RadioButton enabledCheck = createCircularOptionToggle("Enabled", false);

        Label titleLabel = createFieldLabel("Type your custom title here");

        TextField titleField = new TextField();
        titleField.setPromptText("e.g. Reminder, Update, Pinecone");
        titleField.setMinHeight(56);
        titleField.setPrefHeight(56);
        titleField.setStyle(createOutlinedInputStyle());

        Label bodyLabel = createFieldLabel("Type your notification description here");

        TextArea bodyArea = new TextArea();
        bodyArea.setPromptText("e.g. Your appointment is on {date} at {time}");
        bodyArea.setWrapText(true);
        bodyArea.setPrefRowCount(4);
        bodyArea.setPrefHeight(150);
        bodyArea.setStyle(createOutlinedTextAreaStyle());

        Label previewTitle = new Label();
        previewTitle.setFont(Appearance.boldFont(16));
        previewTitle.setTextFill(Color.web(HOME_TEXT_HEX));
        previewTitle.setWrapText(true);

        Label previewBody = new Label();
        previewBody.setFont(Appearance.font(16));
        previewBody.setTextFill(Color.web(HOME_MUTED_HEX));
        previewBody.setWrapText(true);

        Label previewLabel = createSectionTitle("Preview");
        VBox previewBox = createSurfaceCard(24);
        previewBox.setSpacing(12);
        previewBox.setStyle(
                "-fx-background-color: #F7F7F5;" +
                "-fx-border-color: " + HOME_BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;"
        );
        previewBox.getChildren().addAll(previewLabel, previewTitle, previewBody);

        Button saveBtn = new Button("Save");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setMinHeight(58);
        saveBtn.setStyle(createGreenButtonStyle());

        Button resetBtn = new Button("Reset to defaults");
        resetBtn.setMaxWidth(Double.MAX_VALUE);
        resetBtn.setMinHeight(58);
        resetBtn.setStyle(createOutlineActionButtonStyle(HOME_GREEN_HEX, false));

        Runnable updateEnabledStyle = () -> {
            setCircularOptionToggleStyle(enabledCheck, enabledCheck.isSelected());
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

        VBox advancedPanel = createSurfaceCard(28);
        advancedPanel.setSpacing(18);
        VBox typeGroup = new VBox(6, typeLabel, typeCombo);
        VBox titleGroup = new VBox(6, titleLabel, titleField);
        VBox bodyGroup = new VBox(6, bodyLabel, bodyArea);
        advancedPanel.getChildren().addAll(
                typeGroup,
                enabledCheck,
                titleGroup,
                bodyGroup,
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
                setCircularOptionToggleStyle(neutralToggle, true);
                updateEnabledStyle.run();
                updateToggleStyle.run();
                notificationStyle = 1;
            }
            else{
                setCircularOptionToggleStyle(neutralToggle, false);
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
                setCircularOptionToggleStyle(neutralToggle, false);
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

        VBox modeCard = createSurfaceCard(28);
        modeCard.setSpacing(12);
        VBox.setMargin(intro, new Insets(10, 0, 0, 0));
        modeCard.getChildren().addAll(
                createSectionTitle("Privacy mode"),
                neutralIntro,
                neutralToggle,
                intro,
                customToggle
        );

        content.getChildren().addAll(modeCard, advancedPanel);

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
        page.setTop(createHeader("Bookings & Results", false));

        VBox content = new VBox();
        content.setPadding(new Insets(8, 18, 24, 18));
        content.getChildren().add(createActionListCard(
                createActionListItem("calendar", "Book an appointment", "Find a clinic near you", true, () -> navigateTo(BOOK_APPOINTMENT_PAGE)),
                createActionListItem("calendar", "My appointments", "View upcoming & past", true, () -> navigateTo(MY_APPOINTMENTS_PAGE)),
                createActionListItem("kit", "Order home test kit", "Delivered in 2-3 days", true, () -> navigateTo(HOME_TEST_KIT_PAGE)),
                createActionListItem("document", "My test results", "View & download results", true, () -> navigateTo(TEST_RESULTS_PAGE))
        ));

        ScrollPane scrollPane = new ScrollPane(content);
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

        VBox content = new VBox(14);
        content.setPadding(new Insets(8, 18, 24, 18));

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

        VBox introCard = createSurfaceCard(28);
        introCard.getChildren().addAll(
                createSectionTitle("Your appointments"),
                createSectionBody("Review your upcoming bookings and any previous visits saved to your account.")
        );
        content.getChildren().add(introCard);

        if (appointments.isEmpty()) {
            VBox emptyCard = createSurfaceCard(28);
            emptyCard.getChildren().add(createSectionBody("You have no appointments yet."));
            content.getChildren().add(emptyCard);
        } else {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM yyyy • HH:mm");

            for (Appointment appt : appointments) {
                VBox item = createSurfaceCard(24);
                item.setSpacing(10);

                HBox topRow = new HBox(10);
                topRow.setAlignment(Pos.CENTER_LEFT);

                String title = appt.getTitle() != null && !appt.getTitle().isEmpty()
                        ? appt.getTitle()
                        : "Appointment";
                Label titleLabel = new Label(title);
                titleLabel.setFont(Appearance.boldFont(18));
                titleLabel.setTextFill(Color.web(HOME_TEXT_HEX));
                titleLabel.setWrapText(true);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label dateLabel = new Label(appt.getDateTime().format(dateTimeFormatter));
                dateLabel.setFont(Appearance.font(13));
                dateLabel.setWrapText(true);
                dateLabel.setTextFill(Color.web(HOME_MUTED_HEX));

                topRow.getChildren().addAll(titleLabel, spacer, dateLabel);

                Label locationLabel = createSectionBody("Location: " + appt.getLocation());
                locationLabel.setFont(Appearance.font(16));

                item.getChildren().addAll(topRow, locationLabel);

                content.getChildren().add(item);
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
        
        VBox content = new VBox(22);
        content.setPadding(new Insets(8, 18, 24, 18));

        VBox introCard = createSurfaceCard(28);
        introCard.getChildren().addAll(
                createSectionTitle("Order a home kit"),
                createSectionBody("Choose a test kit, add your address, and Pinecone will track the order in the app.")
        );
        
        Label kitLabel = createFieldLabel("Select test kit");
        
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
        kitCombo.setMinHeight(56);
        kitCombo.setPrefHeight(56);
        kitCombo.setStyle(createOutlinedInputStyle());
        
        Label addressLabel = createFieldLabel("Shipping address");
        
        TextArea addressArea = new TextArea();
        addressArea.setPromptText("Enter your full address...");
        addressArea.setPrefRowCount(4);
        addressArea.setWrapText(true);
        addressArea.setStyle(createOutlinedTextAreaStyle());
        
        VBox formCard = createSurfaceCard(28);
        formCard.getChildren().addAll(kitLabel, kitCombo, addressLabel, addressArea);

        VBox infoBox = createSurfaceCard(28);
        Label infoTitle = createSectionTitle("How it works");
        Label infoText = createSectionBody("1. Order your discreetly packaged kit.\n2. Collect your samples at home.\n3. Return using the free postage label.\n4. Get results in this app within 3-5 days.");
        infoBox.getChildren().addAll(infoTitle, infoText);
        
        Button orderBtn = new Button("Order Now");
        orderBtn.setMaxWidth(Double.MAX_VALUE);
        orderBtn.setMinHeight(58);
        orderBtn.setStyle(createGreenButtonStyle());
        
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
        
        content.getChildren().addAll(introCard, formCard, infoBox, orderBtn);
        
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
        
        HBox header = createHeader("Test Results", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> goBack());
        header.getChildren().add(0, backBtn);
        Button downloadBtn = createHomeCircleButton("download", "Download");
        header.getChildren().add(downloadBtn);
        page.setTop(header);
        
        VBox content = new VBox(14);
        content.setPadding(new Insets(8, 18, 24, 18));
        
        VBox introCard = createSurfaceCard(28);
        introCard.getChildren().addAll(
                createSectionTitle("Your results"),
                createSectionBody("Tap a test result below to open the full details. Downloads require your account password.")
        );
        content.getChildren().add(introCard);
        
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
                VBox emptyCard = createSurfaceCard(28);
                emptyCard.getChildren().add(createSectionBody("No test results yet."));
                content.getChildren().add(emptyCard);
            } else {
                Month currentMonth = null;
                for (BackendResult result : backendResults) {
                    LocalDate localDate = backendResultLocalDate(result);
                    Month month = localDate.getMonth();
                    if (currentMonth != month) {
                        currentMonth = month;
                        Label monthLabel = new Label(month.name().charAt(0) + month.name().substring(1).toLowerCase());
                        monthLabel.setFont(Appearance.boldFont(18));
                        monthLabel.setTextFill(Color.web(HOME_MUTED_HEX));
                        monthLabel.setWrapText(true);
                        monthLabel.setPadding(new Insets(10, 0, 0, 2));
                        content.getChildren().add(monthLabel);
                    }
                    content.getChildren().add(createResultListCard(
                            result.getReason() == null || result.getReason().isBlank() ? "Test result" : result.getReason(),
                            localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                            () -> {
                                currentBackendResult = result;
                                currentTestResult = null;
                                navigateTo(TEST_RESULT_DETAIL_PAGE);
                            }
                    ));
                }
            }
        } else {
            List<TestResult> results = currentUser.getTestResults();
            results.sort(Comparator.comparing(TestResult::getLocalDate));

            if (results.isEmpty()) {
                VBox emptyCard = createSurfaceCard(28);
                emptyCard.getChildren().add(createSectionBody("No test results yet."));
                content.getChildren().add(emptyCard);
            } else {
                Month currentMonth = null;
                for (TestResult result : results) {
                    Month month = result.getLocalDate().getMonth();
                    if (currentMonth != month) {
                        currentMonth = month;
                        Label monthLabel = new Label(month.name().charAt(0) + month.name().substring(1).toLowerCase());
                        monthLabel.setFont(Appearance.boldFont(18));
                        monthLabel.setTextFill(Color.web(HOME_MUTED_HEX));
                        monthLabel.setWrapText(true);
                        monthLabel.setPadding(new Insets(10, 0, 0, 2));
                        content.getChildren().add(monthLabel);
                    }
                    content.getChildren().add(createResultListCard(
                            result.getTestType(),
                            result.getLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                            () -> {
                                currentTestResult = result;
                                currentBackendResult = null;
                                navigateTo(TEST_RESULT_DETAIL_PAGE);
                            }
                    ));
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
        header.setPadding(new Insets(20, 18, 18, 18));
        header.setSpacing(14);
        
        if (showBack) {
            Button backBtn = createIconButton(null, "←", 24);
            backBtn.setOnAction(e -> goBack());
            header.getChildren().add(backBtn);
        }
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(javafx.scene.text.Font.font("Arial", FontWeight.BLACK, Appearance.scaledSize(31)));
        titleLabel.setTextFill(Color.web(HOME_TEXT_HEX));
        titleLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(titleLabel, spacer);
        return header;
    }
    
    private Button createIconButton(String iconName, String fallbackEmoji, int size) {
        Button btn = new Button();
        if (iconName == null && "←".equals(fallbackEmoji)) {
            btn.setMinSize(40, 40);
            btn.setPrefSize(40, 40);
            btn.setMaxSize(40, 40);
            btn.setAlignment(Pos.CENTER);
            btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

            Node graphic = null;
            try (InputStream is = getClass().getResourceAsStream("/icons/arrow.png")) {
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
                arrow.setTextFill(Color.web(HOME_TEXT_HEX));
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

    private VBox createSurfaceCard(double padding) {
        VBox card = new VBox();
        card.setPadding(new Insets(padding));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + HOME_BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;"
        );
        return card;
    }

    private Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Appearance.boldFont(20));
        label.setTextFill(Color.web(HOME_TEXT_HEX));
        label.setWrapText(true);
        return label;
    }

    private Label createSectionBody(String text) {
        Label label = new Label(text);
        label.setFont(Appearance.font(16));
        label.setTextFill(Color.web(HOME_MUTED_HEX));
        label.setWrapText(true);
        label.setLineSpacing(4);
        return label;
    }

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Appearance.font(17));
        label.setTextFill(Color.web(HOME_MUTED_HEX));
        label.setWrapText(true);
        return label;
    }

    private String createGreenButtonStyle() {
        return "-fx-background-color: " + HOME_GREEN_HEX + ";" +
                "-fx-text-fill: " + HOME_TEXT_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 999;" +
                "-fx-cursor: hand;";
    }

    private String createOutlineActionButtonStyle(String borderHex, boolean tinted) {
        return "-fx-background-color: " + (tinted ? "#FFF1F0" : "white") + ";" +
                "-fx-border-color: " + borderHex + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 999;" +
                "-fx-background-radius: 999;" +
                "-fx-text-fill: " + borderHex + ";" +
                "-fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(16) + "px; -fx-font-weight: bold;";
    }

    private String createOutlinedInputStyle() {
        return "-fx-background-color: white;" +
                "-fx-border-color: " + HOME_BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-padding: 0 16 0 16;" +
                "-fx-font-size: " + Appearance.scaledSize(17) + "px;" +
                "-fx-text-fill: " + HOME_TEXT_HEX + ";";
    }

    private String createOutlinedTextAreaStyle() {
        return "-fx-background-color: white;" +
                "-fx-control-inner-background: white;" +
                "-fx-border-color: " + HOME_BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-background-insets: 0;" +
                "-fx-padding: 12 16 12 16;" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-text-fill: " + HOME_TEXT_HEX + ";";
    }

    private String createFilledInputStyle() {
        return "-fx-background-color: #EFEFED;" +
                "-fx-border-color: #D9D9D3;" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-padding: 0 16 0 16;" +
                "-fx-font-size: " + Appearance.scaledSize(17) + "px;" +
                "-fx-text-fill: " + HOME_TEXT_HEX + ";";
    }

    private RadioButton createCircularOptionToggle(String text, boolean selected) {
        RadioButton toggle = new RadioButton(text);
        toggle.setSelected(selected);
        toggle.setWrapText(true);
        toggle.setGraphicTextGap(12);
        toggle.setPadding(Insets.EMPTY);
        setCircularOptionToggleStyle(toggle, selected);
        return toggle;
    }

    private void setCircularOptionToggleStyle(RadioButton toggle, boolean active) {
        toggle.setFont(Appearance.boldFont(14));
        toggle.setTextFill(Color.web(active ? HOME_GREEN_HEX : Appearance.PRIMARY_HEX));
        toggle.setStyle(
                "-fx-cursor: hand;" +
                "-fx-padding: 0;" +
                "-fx-radio-color: white;"
        );
    }

    private Button createOutlineActionButton(String text, String borderHex, boolean tinted) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(58);
        button.setPrefHeight(58);
        button.setStyle(createOutlineActionButtonStyle(borderHex, tinted));
        return button;
    }

    private Node createResultListCard(String title, String subtitle, Runnable action) {
        HBox item = new HBox(16);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(20));
        item.setMaxWidth(Double.MAX_VALUE);
        item.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + HOME_BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;"
        );
        item.setOnMouseClicked(e -> action.run());

        StackPane iconBox = new StackPane(createHomeLineIcon("document", Color.web(HOME_GREEN_HEX), 22));
        iconBox.setMinSize(42, 42);
        iconBox.setPrefSize(42, 42);
        iconBox.setMaxSize(42, 42);
        iconBox.setStyle("-fx-background-color: #EFFAF2; -fx-background-radius: 14;");

        VBox labels = new VBox(4);
        HBox.setHgrow(labels, Priority.ALWAYS);
        Label titleLabel = new Label(title);
        titleLabel.setFont(Appearance.boldFont(17));
        titleLabel.setTextFill(Color.web(HOME_TEXT_HEX));
        titleLabel.setWrapText(true);

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Appearance.font(14));
        subtitleLabel.setTextFill(Color.web(HOME_MUTED_HEX));

        labels.getChildren().addAll(titleLabel, subtitleLabel);

        Label arrow = new Label("›");
        arrow.setFont(Appearance.font(28));
        arrow.setTextFill(Color.web("#D3D8E0"));
        item.getChildren().addAll(iconBox, labels, arrow);
        return item;
    }

    private String getCurrentDisplayName() {
        String firstName = tokenManager.getUserFirstName();
        String lastName = tokenManager.getUserLastName();
        if (firstName != null && !firstName.isBlank()) {
            return lastName != null && !lastName.isBlank()
                    ? firstName.trim() + " " + lastName.trim()
                    : firstName.trim();
        }
        if (currentUser.getName() != null && !currentUser.getName().isBlank()) {
            return currentUser.getName();
        }
        return "Random User";
    }

    private String getCurrentDisplayEmail() {
        if (tokenManager.getUserEmail() != null && !tokenManager.getUserEmail().isBlank()) {
            return tokenManager.getUserEmail();
        }
        if (currentUser.getEmail() != null && !currentUser.getEmail().isBlank()) {
            return currentUser.getEmail();
        }
        return "random@gmail.com";
    }

    private VBox createActionListCard(Node... items) {
        VBox card = new VBox();
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPadding(new Insets(1));
        card.setStyle(
                "-fx-background-color: " + HOME_BORDER_HEX + ";" +
                "-fx-background-radius: 24;" +
                "-fx-border-radius: 24;"
        );

        VBox inner = new VBox();
        inner.setMaxWidth(Double.MAX_VALUE);
        inner.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 23;" +
                "-fx-border-radius: 23;"
        );

        Rectangle clip = new Rectangle();
        clip.arcWidthProperty().set(50);
        clip.arcHeightProperty().set(50);
        clip.widthProperty().bind(inner.widthProperty());
        clip.heightProperty().bind(inner.heightProperty());
        inner.setClip(clip);

        for (int i = 0; i < items.length; i++) {
            inner.getChildren().add(items[i]);
            if (i < items.length - 1) {
                Region divider = new Region();
                divider.setPrefHeight(1);
                divider.setStyle("-fx-background-color: " + HOME_BORDER_HEX + ";");
                inner.getChildren().add(divider);
            }
        }
        card.getChildren().add(inner);
        return card;
    }

    private HBox createActionListItem(String iconType, String title, String subtitle, boolean greenIcon, Runnable action) {
        HBox item = new HBox(18);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(17, 22, 17, 22));
        item.setMinHeight(86);
        item.setPrefHeight(86);
        item.setMaxWidth(Double.MAX_VALUE);
        item.setStyle("-fx-background-color: white; -fx-cursor: hand;");
        if (action != null) {
            item.setOnMouseClicked(e -> action.run());
        }

        Color iconColor = greenIcon ? Color.web(HOME_GREEN_HEX) : Color.web("#727888");
        StackPane iconBox = new StackPane(createActionListIcon(iconType, iconColor, 26));
        iconBox.setMinSize(46, 46);
        iconBox.setPrefSize(46, 46);
        iconBox.setMaxSize(46, 46);
        iconBox.setStyle("-fx-background-color: " + (greenIcon ? "#EFFAF2" : "#EFEFED") + "; -fx-background-radius: 14;");

        VBox labels = new VBox(5);
        labels.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(labels, Priority.ALWAYS);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Appearance.font(20));
        titleLabel.setTextFill(Color.web(HOME_TEXT_HEX));
        titleLabel.setWrapText(true);

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Appearance.font(16));
        subtitleLabel.setTextFill(Color.web("#8B93A5"));
        subtitleLabel.setWrapText(true);

        labels.getChildren().addAll(titleLabel, subtitleLabel);

        Label arrow = new Label("›");
        arrow.setFont(Appearance.font(32));
        arrow.setTextFill(Color.web("#D3D8E0"));
        arrow.setMinWidth(Region.USE_PREF_SIZE);
        arrow.setMaxWidth(Region.USE_PREF_SIZE);

        item.getChildren().addAll(iconBox, labels, arrow);
        return item;
    }

    private Node createActionListIcon(String iconType, Color tintColor, double size) {
        String iconName = switch (iconType) {
            case "profile" -> "profile.png";
            case "settings" -> "settings.png";
            case "bell" -> "bell.png";
            case "document" -> "file.png";
            case "calendar" -> "calendar.png";
            case "kit" -> "medicine-kit.png";
            default -> null;
        };
        if (iconName != null) {
            return createTintedPngIcon(iconName, tintColor, size);
        }
        return createHomeLineIcon(iconType, tintColor, size);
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
        StackPane shell = new StackPane();
        shell.setPadding(new Insets(0, 22, 14, 22));
        shell.setStyle("-fx-background-color: " + HOME_BG_HEX + ";");

        HBox nav = new HBox();
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(10, 16, 10, 16));
        nav.setMinHeight(66);
        nav.setPrefHeight(66);
        nav.setMaxWidth(Double.MAX_VALUE);
        nav.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 30;" +
                "-fx-border-radius: 30;" +
                "-fx-border-color: #E4E4E0;" +
                "-fx-border-width: 1;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.14), 18, 0.12, 0, 5);"
        );

        Button bookingsBtn = createNavButton("calendar", "Results", isBookingsPage(currentPageId));
        bookingsBtn.setOnAction(e -> navigateTo(BOOKINGS_AND_RESULTS_PAGE));

        Button homeBtn = createNavButton("home", "Home", WELCOME_PAGE.equals(currentPageId));
        homeBtn.setOnAction(e -> navigateTo(WELCOME_PAGE));

        Button searchBtn = createNavButton("search", "Search", SEARCH_PAGE.equals(currentPageId));
        searchBtn.setOnAction(e -> navigateTo(SEARCH_PAGE));

        Button settingsBtn = createNavButton("settings", "Settings", SETTINGS_PAGE.equals(currentPageId));
        settingsBtn.setOnAction(e -> navigateTo(SETTINGS_PAGE));

        Region s1 = new Region(); HBox.setHgrow(s1, Priority.ALWAYS);
        Region s2 = new Region(); HBox.setHgrow(s2, Priority.ALWAYS);
        Region s3 = new Region(); HBox.setHgrow(s3, Priority.ALWAYS);

        nav.getChildren().addAll(bookingsBtn, s1, homeBtn, s2, searchBtn, s3, settingsBtn);
        shell.getChildren().add(nav);
        return shell;
    }

    private boolean isBookingsPage(String pageId) {
        return BOOKINGS_AND_RESULTS_PAGE.equals(pageId) ||
                BOOK_APPOINTMENT_PAGE.equals(pageId) ||
                MY_APPOINTMENTS_PAGE.equals(pageId) ||
                TEST_RESULTS_PAGE.equals(pageId) ||
                TEST_RESULT_DETAIL_PAGE.equals(pageId) ||
                HOME_TEST_KIT_PAGE.equals(pageId) ||
                HOME_KIT_HISTORY_PAGE.equals(pageId);
    }

    private Button createNavButton(String iconType, String tooltip, boolean selected) {
        Button btn = new Button();
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        btn.setTooltip(new Tooltip(tooltip));
        btn.setMinSize(72, 48);
        btn.setPrefSize(72, 48);
        btn.setMaxSize(72, 48);

        VBox graphic = new VBox(4);
        graphic.setAlignment(Pos.CENTER);
        Color iconColor = selected ? Color.web(HOME_GREEN_HEX) : Color.web("#D4DAE4");
        graphic.getChildren().add(createNavIcon(iconType, iconColor, 25));
        Circle dot = new Circle(3.2, selected ? iconColor : Color.TRANSPARENT);
        graphic.getChildren().add(dot);
        btn.setGraphic(graphic);
        btn.setStyle(
                "-fx-background-color: " + (selected ? "#E9F7EC" : "transparent") + ";" +
                "-fx-background-radius: 999;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 0;"
        );
        return btn;
    }

    private Node createNavIcon(String iconType, Color tintColor, double size) {
        String iconName = switch (iconType) {
            case "calendar" -> "calendar.png";
            case "settings" -> "settings.png";
            default -> null;
        };
        if (iconName != null) {
            return createTintedPngIcon(iconName, tintColor, size);
        }
        return createHomeLineIcon(iconType, tintColor, size);
    }

    private Node createTintedPngIcon(String iconName, Color tintColor, double size) {
        try (InputStream is = getClass().getResourceAsStream("/icons/" + iconName)) {
            if (is != null) {
                ImageView iv = new ImageView(new Image(is));
                iv.setFitWidth(size);
                iv.setFitHeight(size);
                iv.setPreserveRatio(true);
                if (tintColor != null) {
                    iv.setEffect(new Blend(
                            BlendMode.SRC_ATOP,
                            null,
                            new ColorInput(0, 0, size, size, tintColor)
                    ));
                }
                return iv;
            }
        } catch (Exception ignored) {
        }
        return createHomeLineIcon("document", tintColor, size);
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
