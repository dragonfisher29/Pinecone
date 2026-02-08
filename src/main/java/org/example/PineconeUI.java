package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// to run: type in command line
// mvn clean compile exec:java "-Dexec.mainClass=org.example.PineconeUI"

public class PineconeUI extends Application {

    private Stage primaryStage;
    private BorderPane rootLayout;
    private StackPane contentArea;
    
    private final User currentUser;
    private final List<Article> articles = new ArrayList<>();
    
    // Page identifiers
    private static final String WELCOME_PAGE = "welcome";
    private static final String SETTINGS_PAGE = "settings";
    private static final String BOOKINGS_AND_RESULTS_PAGE = "bookingsAndResults";
    private static final String TEST_RESULTS_PAGE = "testResults";
    private static final String ARTICLE_DETAIL_PAGE = "articleDetail";
    private static final String TEST_RESULT_DETAIL_PAGE = "testResultDetail";
    private static final String HOME_TEST_KIT_PAGE = "homeTestKit";
    private static final String MY_KIT_ORDERS_PAGE = "myKitOrders";
    
    // Dummy Data
    private static final String[] SETTINGS_ITEMS = {"Profile", "Appearance", "Notifications", "Account", "My Data", "Privacy"};
    private static final String[] SETTINGS_EMOJIS = {"👤", "🎨", "🔔", "👤", "📊", "🔒"};
    
    private Article currentArticle;
    private TestResult currentTestResult;

    // Constructor for JavaFX (no-args required)
    public PineconeUI() {
        // Create sample user data
        this.currentUser = new User("John Doe", "JDoe", "jdoe@gmail.com", "12345678", 29, "Male", "Straight");
        
        // Add test results
        currentUser.addTestResult(new TestResult(1, "HIV", "Negative", LocalDate.of(2025, 9, 10)));
        currentUser.addTestResult(new TestResult(2, "Chlamydia", "Negative", LocalDate.of(2025, 9, 15)));
        currentUser.addTestResult(new TestResult(3, "Gonorrhea", "Negative", LocalDate.of(2025, 9, 20)));
        currentUser.addTestResult(new TestResult(4, "Syphilis", "Negative", LocalDate.of(2025, 10, 5)));
        currentUser.addTestResult(new TestResult(5, "Hepatitis B", "Negative", LocalDate.of(2025, 10, 12)));
        currentUser.addTestResult(new TestResult(6, "Hepatitis C", "Negative", LocalDate.of(2025, 11, 1)));
        
        // Add sample articles
        articles.add(new Article(
            "Article 1", "Short Read", 
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie.",
            "Full content for Article 1...", "Dr. Jane Smith", "January 15, 2026"
        ));
        articles.add(new Article(
            "Article 2", "Long Read", 
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie.",
            "Full content for Article 2...", "Dr. John Doe", "January 20, 2026"
        ));
    }

    // Constructor for direct usage if needed (though Application.launch creates its own instance)
    public PineconeUI(User user) {
        this.currentUser = user;
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Pinecone App");
        
        initializeUI();
        
        Scene scene = new Scene(rootLayout, 375, 667);
        stage.setScene(scene);
        stage.show();
    }

    private void initializeUI() {
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: white;");
        
        contentArea = new StackPane();
        rootLayout.setCenter(contentArea);
        
        // Initial Page
        navigateTo(WELCOME_PAGE);
        
        // Bottom Navigation
        rootLayout.setBottom(createBottomNavigation());
    }

    private void navigateTo(String pageId) {
        Node page = null;
        switch (pageId) {
            case WELCOME_PAGE:
                page = createWelcomePage();
                break;
            case SETTINGS_PAGE:
                page = createSettingsPage();
                break;
            case BOOKINGS_AND_RESULTS_PAGE:
                page = createBookingsAndResultsPage();
                break;
            case TEST_RESULTS_PAGE:
                page = createTestResultsPage();
                break;
            case ARTICLE_DETAIL_PAGE:
                page = createArticleDetailPage();
                break;
            case TEST_RESULT_DETAIL_PAGE:
                page = createTestResultDetailPage();
                break;
            case HOME_TEST_KIT_PAGE:
                page = createHomeTestKitPage();
                break;
            case MY_KIT_ORDERS_PAGE:
                page = createMyKitOrdersPage();
                break;
        }
        
        if (page != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(page);
        }
    }

    // ==================== WELCOME PAGE ====================
    private Node createWelcomePage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setSpacing(10);
        
        Label welcomeLabel = new Label("Welcome");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button notifBtn = createIconButton("bell.png", "🔔", 24);
        notifBtn.setTooltip(new Tooltip("Notifications"));
        
        Button settingsBtn = createIconButton("settings.png", "⚙", 24);
        settingsBtn.setTooltip(new Tooltip("Settings"));
        settingsBtn.setOnAction(e -> navigateTo(SETTINGS_PAGE));
        
        header.getChildren().addAll(welcomeLabel, spacer, notifBtn, settingsBtn);
        page.setTop(header);

        // Content
        VBox content = new VBox(20);
        content.setPadding(new Insets(10, 20, 20, 20));
        
        // Advice Section
        content.getChildren().add(createAdvicePanel());
        
        // Personalised Articles
        Label articlesTitle = new Label("Personalised Articles");
        articlesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        content.getChildren().add(articlesTitle);
        
        for (Article article : articles) {
            content.getChildren().add(createArticleItem(article));
        }
        
        // Search Button
        Button searchBtn = createStyledButton("menu.png", "☰", "Search information", Color.rgb(230, 230, 235));
        content.getChildren().add(searchBtn);
        
        // Bookings Button
        Button bookingsBtn = createStyledButton("calendar.png", "📅", "Bookings and Results", Color.WHITE);
        bookingsBtn.setOnAction(e -> navigateTo(BOOKINGS_AND_RESULTS_PAGE));
        content.getChildren().add(bookingsBtn);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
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
        imagePlaceholder.setStyle("-fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-color: white;");
        Label imgLabel = new Label("🖼");
        imgLabel.setFont(Font.font(40));
        imagePlaceholder.getChildren().add(imgLabel);
        
        VBox textPanel = new VBox(5);
        Label title = new Label("Advice");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        Text desc = new Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie.");
        desc.setWrappingWidth(200);
        desc.setFont(Font.font("Arial", 12));
        
        textPanel.getChildren().addAll(title, desc);
        panel.getChildren().addAll(imagePlaceholder, textPanel);
        
        return panel;
    }

    private Node createArticleItem(Article article) {
        VBox panel = new VBox(5);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: white; -fx-cursor: hand;");
        panel.setOnMouseClicked(e -> {
            currentArticle = article;
            navigateTo(ARTICLE_DETAIL_PAGE);
        });

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label(article.getTitle());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        Label badge = new Label(article.getReadType());
        badge.setFont(Font.font("Arial", 10));
        badge.setPadding(new Insets(2, 6, 2, 6));
        badge.setStyle("-fx-border-color: grey; -fx-border-radius: 10; -fx-text-fill: grey;");
        
        header.getChildren().addAll(title, badge);
        
        Text desc = new Text(article.getShortDescription());
        desc.setWrappingWidth(300);
        desc.setFont(Font.font("Arial", 12));
        
        panel.getChildren().addAll(header, desc);
        return panel;
    }

    // ==================== ARTICLE DETAIL PAGE ====================
    private Node createArticleDetailPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        
        page.setTop(createHeader("Article", true));
        
        if (currentArticle == null) return page;

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(currentArticle.getTitle());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        Label badge = new Label(currentArticle.getReadType());
        badge.setStyle("-fx-border-color: grey; -fx-border-radius: 10; -fx-padding: 2 6;");
        titleBox.getChildren().addAll(title, badge);
        
        Label author = new Label("By " + currentArticle.getAuthor());
        author.setFont(Font.font("Arial", javafx.scene.text.FontPosture.ITALIC, 14));
        author.setTextFill(Color.GRAY);
        
        Label date = new Label(currentArticle.getDate());
        date.setTextFill(Color.GRAY);
        
        Text fullContent = new Text(currentArticle.getFullContent());
        fullContent.setWrappingWidth(335);
        fullContent.setFont(Font.font("Arial", 14));
        
        content.getChildren().addAll(titleBox, author, date, fullContent);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== SETTINGS PAGE ====================
    private Node createSettingsPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        page.setTop(createHeader("Settings", true));
        
        VBox list = new VBox();
        
        for (int i = 0; i < SETTINGS_ITEMS.length; i++) {
            list.getChildren().add(createListItem(null, SETTINGS_EMOJIS[i], SETTINGS_ITEMS[i]));
            if (i < SETTINGS_ITEMS.length - 1) list.getChildren().add(createDivider());
        }
        
        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== BOOKINGS AND RESULTS PAGE ====================
    private Node createBookingsAndResultsPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        page.setTop(createHeader("Bookings and Results", true));
        
        VBox list = new VBox();
        
        list.getChildren().add(createListItem(null, "📅", "Book an appointment"));
        list.getChildren().add(createDivider());
        list.getChildren().add(createListItem(null, "📁", "My appointments"));
        list.getChildren().add(createDivider());
        
        HBox bookKitItem = createListItem(null, "📅", "Book a home test kit");
        bookKitItem.setOnMouseClicked(e -> navigateTo(HOME_TEST_KIT_PAGE));
        list.getChildren().add(bookKitItem);
        list.getChildren().add(createDivider());

        HBox myOrdersItem = createListItem(null, "📦", "My kit orders");
        myOrdersItem.setOnMouseClicked(e -> navigateTo(MY_KIT_ORDERS_PAGE));
        list.getChildren().add(myOrdersItem);
        list.getChildren().add(createDivider());
        
        HBox testResultsItem = createListItem(null, "📁", "My test results");
        testResultsItem.setOnMouseClicked(e -> navigateTo(TEST_RESULTS_PAGE));
        list.getChildren().add(testResultsItem);
        
        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== TEST RESULTS PAGE ====================
    private Node createTestResultsPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        
        HBox header = createHeader("Test Results", true);
        Button editBtn = createIconButton("edit.png", "✎", 20);
        Button delBtn = createIconButton("delete.png", "🗑", 20);
        HBox icons = new HBox(10, editBtn, delBtn);
        header.getChildren().add(icons);
        page.setTop(header);
        
        VBox content = new VBox(5);
        content.setPadding(new Insets(20));
        
        List<TestResult> results = currentUser.getTestResults();
        results.sort(Comparator.comparing(TestResult::getLocalDate));
        
        Month currentMonth = null;
        for (TestResult result : results) {
            Month month = result.getLocalDate().getMonth();
            if (currentMonth != month) {
                currentMonth = month;
                Label monthLabel = new Label(month.name().charAt(0) + month.name().substring(1).toLowerCase());
                monthLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                monthLabel.setPadding(new Insets(15, 0, 5, 0));
                content.getChildren().add(monthLabel);
            }
            
            HBox item = new HBox(15);
            item.setAlignment(Pos.CENTER_LEFT);
            item.setPadding(new Insets(10, 5, 10, 5));
            item.setStyle("-fx-cursor: hand; -fx-background-color: transparent;");
            item.setOnMouseClicked(e -> {
                currentTestResult = result;
                navigateTo(TEST_RESULT_DETAIL_PAGE);
            });
            
            Label bullet = new Label("•");
            bullet.setTextFill(Color.GRAY);
            bullet.setFont(Font.font(20));
            
            VBox info = new VBox(4);
            Label typeLabel = new Label(result.getTestType());
            typeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            
            Label dateLabel = new Label(result.getLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            dateLabel.setTextFill(Color.GRAY);
            dateLabel.setFont(Font.font("Arial", 12));
            
            info.getChildren().addAll(typeLabel, dateLabel);
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            
            Label arrow = new Label("›");
            arrow.setTextFill(Color.GRAY);
            arrow.setFont(Font.font(24));
            
            item.getChildren().addAll(bullet, info, spacer, arrow);
            content.getChildren().add(item);
        }
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== HOME TEST KIT PAGE ====================
    private Node createHomeTestKitPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        
        HBox header = createHeader("Order Test Kit", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> navigateTo(BOOKINGS_AND_RESULTS_PAGE));
        header.getChildren().add(0, backBtn);
        page.setTop(header);
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        
        Text intro = new Text("Select the test kits you would like to order. They will be delivered to your registered address.");
        intro.setWrappingWidth(335);
        intro.setFont(Font.font("Arial", 14));
        
        VBox kitList = new VBox(10);
        CheckBox kit1 = new CheckBox("General STI Kit (Chlamydia, Gonorrhea)");
        kit1.setFont(Font.font("Arial", 16));
        
        CheckBox kit2 = new CheckBox("HIV Self-Test");
        kit2.setFont(Font.font("Arial", 16));
        
        CheckBox kit3 = new CheckBox("Syphilis Test");
        kit3.setFont(Font.font("Arial", 16));
        
        kitList.getChildren().addAll(kit1, kit2, kit3);
        
        VBox shippingInfo = new VBox(5);
        Label shipTitle = new Label("Shipping Address:");
        shipTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        TextArea addressField = new TextArea();
        addressField.setPromptText("Enter your shipping address");
        addressField.setPrefRowCount(3);
        addressField.setWrapText(true);
        addressField.setFont(Font.font("Arial", 14));
        shippingInfo.getChildren().addAll(shipTitle, addressField);
        
        Button orderBtn = new Button("Place Order");
        orderBtn.setMaxWidth(Double.MAX_VALUE);
        orderBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 16px; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        orderBtn.setOnAction(e -> {
            String addressStr = addressField.getText().trim();
            if (!kit1.isSelected() && !kit2.isSelected() && !kit3.isSelected()) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Please select at least one test kit.");
                alert.showAndWait();
            } else if (addressStr.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Please enter a shipping address.");
                alert.showAndWait();
            } else {
                if (kit1.isSelected()) {
                    currentUser.addBookingTestKit(new BookingTestKits(
                        (int)(Math.random() * 10000), "General STI Kit", LocalDateTime.now(), "Home Kit", "Ordered", addressStr));
                }
                if (kit2.isSelected()) {
                    currentUser.addBookingTestKit(new BookingTestKits(
                        (int)(Math.random() * 10000), "HIV Self-Test", LocalDateTime.now(), "Home Kit", "Ordered", addressStr));
                }
                if (kit3.isSelected()) {
                    currentUser.addBookingTestKit(new BookingTestKits(
                        (int)(Math.random() * 10000), "Syphilis Test", LocalDateTime.now(), "Home Kit", "Ordered", addressStr));
                }
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Order placed successfully! You can view it in My Kit Orders.");
                alert.showAndWait();
                navigateTo(BOOKINGS_AND_RESULTS_PAGE);
            }
        });
        
        content.getChildren().addAll(intro, kitList, new Separator(), shippingInfo, new Separator(), orderBtn);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== MY KIT ORDERS PAGE ====================
    private Node createMyKitOrdersPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        
        HBox header = createHeader("My Kit Orders", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> navigateTo(BOOKINGS_AND_RESULTS_PAGE));
        header.getChildren().add(0, backBtn);
        page.setTop(header);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        List<BookingTestKits> bookings = currentUser.getBookingTestKits();
        if (bookings.isEmpty()) {
            Label emptyLabel = new Label("No active orders.");
            emptyLabel.setFont(Font.font("Arial", 16));
            emptyLabel.setTextFill(Color.GRAY);
            content.getChildren().add(emptyLabel);
        } else {
            // Sort by date (newest first)
            bookings.sort((b1, b2) -> b2.getLocalDateTime().compareTo(b1.getLocalDateTime()));
            
            for (BookingTestKits booking : bookings) {
                VBox card = new VBox(8);
                card.setPadding(new Insets(15));
                card.setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0; -fx-border-radius: 8; -fx-background-radius: 8;");
                
                HBox topRow = new HBox();
                Label nameLabel = new Label(booking.getKitName());
                nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                Label statusLabel = new Label(booking.getStatus());
                statusLabel.setStyle("-fx-text-fill: white; -fx-background-color: #2196F3; -fx-padding: 3 8; -fx-background-radius: 10; -fx-font-size: 12px;");
                topRow.getChildren().addAll(nameLabel, spacer, statusLabel);
                
                Label dateLabel = new Label("Ordered on: " + booking.getDateString());
                dateLabel.setTextFill(Color.GRAY);
                
                Label addrLabel = new Label("Ship to: " + booking.getAddress());
                addrLabel.setTextFill(Color.GRAY);
                
                card.getChildren().addAll(topRow, dateLabel, addrLabel);
                content.getChildren().add(card);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== TEST RESULT DETAIL PAGE ====================
    private Node createTestResultDetailPage() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: white;");
        
        // Custom header action to go back to Test Results instead of Welcome
        HBox header = createHeader("Test Detail", false);
        Button backBtn = createIconButton(null, "←", 24);
        backBtn.setOnAction(e -> navigateTo(TEST_RESULTS_PAGE));
        // Insert back button at index 0
        header.getChildren().add(0, backBtn);
        
        page.setTop(header);
        
        if (currentTestResult == null) return page;
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        
        // Test Type
        Label typeLabel = new Label(currentTestResult.getTestType());
        typeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        
        // Date
        Label dateLabel = new Label("Date: " + currentTestResult.getLocalDate().format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        dateLabel.setFont(Font.font("Arial", 16));
        dateLabel.setTextFill(Color.GRAY);
        
        // Result Status
        VBox resultBox = new VBox(10);
        resultBox.setStyle("-fx-background-color: #F5F5F5; -fx-padding: 20; -fx-background-radius: 10; -fx-border-color: #E0E0E0; -fx-border-radius: 10;");
        
        Label statusTitle = new Label("Your Result");
        statusTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statusTitle.setTextFill(Color.GRAY);
        
        Label statusValue = new Label(currentTestResult.getResult());
        statusValue.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Color coding logic
        String res = currentTestResult.getResult().toLowerCase();
        String interpretationText = "";
        
        if (res.contains("negative") || res.contains("normal") || res.contains("non-reactive")) {
            statusValue.setTextFill(Color.GREEN);
            interpretationText = "No infection was detected at the time of testing. It is recommended to continue regular screening.";
        } else if (res.contains("positive") || res.contains("reactive")) {
            statusValue.setTextFill(Color.RED);
            interpretationText = "The test result indicates a possible infection. Please schedule an appointment with a healthcare provider for confirmation and treatment.";
        } else {
             statusValue.setTextFill(Color.DARKBLUE);
             interpretationText = "The result is available. Please consult with your doctor for a detailed explanation.";
        }
        
        resultBox.getChildren().addAll(statusTitle, statusValue);
        
        // Interpretation Section
        VBox interpBox = new VBox(10);
        Label interpTitle = new Label("What this means");
        interpTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        Text interpDesc = new Text(interpretationText);
        interpDesc.setFont(Font.font("Arial", 14));
        interpDesc.setWrappingWidth(335);
        interpDesc.setFill(Color.DARKGRAY);
        
        interpBox.getChildren().addAll(interpTitle, interpDesc);
        
        // Actions
        Button downloadBtn = createStyledButton("download.png", "⬇", "Download Official Report", Color.WHITE);
        downloadBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Downloading report... (This is a demo)");
            alert.showAndWait();
        });
        
        content.getChildren().addAll(typeLabel, dateLabel, resultBox, interpBox, new Separator(), downloadBtn);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");
        page.setCenter(scrollPane);
        
        return page;
    }

    // ==================== HELPERS ====================
    
    private HBox createHeader(String title, boolean showBack) {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setSpacing(10);
        
        if (showBack) {
            Button backBtn = createIconButton(null, "←", 24);
            backBtn.setOnAction(e -> navigateTo(WELCOME_PAGE));
            header.getChildren().add(backBtn);
        }
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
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
            label.setFont(Font.font(size));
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
        btn.setStyle("-fx-background-color: " + hexColor + "; -fx-border-color: #C8C8C8; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 16px;");
        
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
            l.setFont(Font.font(16));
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
        item.setStyle("-fx-cursor: hand; -fx-background-color: white;");
        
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
            l.setFont(Font.font(20));
            graphic = l;
        }
        
        Label textLabel = new Label(text);
        textLabel.setFont(Font.font(16));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label arrow = new Label("›");
        arrow.setFont(Font.font(24));
        arrow.setTextFill(Color.GRAY);
        
        item.getChildren().addAll(graphic, textLabel, spacer, arrow);
        return item;
    }
    
    private Region createDivider() {
        Region div = new Region();
        div.setStyle("-fx-background-color: #E6E6E6;");
        div.setPrefHeight(1);
        return div;
    }
    
    private Node createBottomNavigation() {
        HBox nav = new HBox();
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(10));
        nav.setStyle("-fx-background-color: #FAFAFA; -fx-border-color: #DCDCDC; -fx-border-width: 1 0 0 0;");
        
        Button homeBtn = createNavButton("home.png", "🏠", "Home");
        homeBtn.setOnAction(e -> navigateTo(WELCOME_PAGE));
        
        Button searchBtn = createNavButton("search.png", "🔍", "Search");
        
        Button profileBtn = createNavButton("profile.png", "👤", "Profile");
        profileBtn.setOnAction(e -> navigateTo(SETTINGS_PAGE));
        
        Region s1 = new Region(); HBox.setHgrow(s1, Priority.ALWAYS);
        Region s2 = new Region(); HBox.setHgrow(s2, Priority.ALWAYS);
        
        nav.getChildren().addAll(homeBtn, s1, searchBtn, s2, profileBtn);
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
            l.setFont(Font.font(24));
            graphic = l;
        }
        
        btn.setGraphic(graphic);
        btn.setText(text);
        btn.setFont(Font.font(10));
        return btn;
    }
    
    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }
}
