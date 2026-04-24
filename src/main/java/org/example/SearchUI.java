package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

public class SearchUI {

    private static final String PAGE_BG_HEX = "#F7F7F4";
    private static final String TEXT_HEX = "#111214";
    private static final String MUTED_HEX = "#707789";
    private static final String GREEN_HEX = "#1bb353";
    private static final String BORDER_HEX = "#E8E8E5";

    private static VBox cachedRoot;
    private static TextField cachedInput;
    private static VBox cachedResultsBox;
    private static FlowPane cachedFilterRow;
    private static String selectedFilter = "All";
    private static final PauseTransition SEARCH_DEBOUNCE = new PauseTransition(Duration.millis(300));

    public static void clearCache() {
        cachedRoot = null;
        cachedInput = null;
        cachedResultsBox = null;
        cachedFilterRow = null;
        selectedFilter = "All";
    }

    public static Node createSearchPage() {
        if (cachedRoot != null) {
            runSearch();
            return cachedRoot;
        }

        VBox content = new VBox(14);
        content.setPadding(new Insets(18, 18, 24, 18));
        content.setStyle("-fx-background-color: " + PAGE_BG_HEX + ";");

        Label title = new Label("Search");
        title.setFont(Font.font("Arial", FontWeight.BLACK, Appearance.scaledSize(31)));
        title.setTextFill(Color.web(TEXT_HEX));

        cachedInput = new TextField();
        cachedInput.setPromptText("Search articles...");
        cachedInput.setMinHeight(52);
        cachedInput.setPrefHeight(52);
        cachedInput.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #D9D9D3;" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;" +
                "-fx-padding: 0 18 0 52;" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-prompt-text-fill: " + MUTED_HEX + ";" +
                "-fx-text-fill: " + TEXT_HEX + ";"
        );

        StackPane searchField = new StackPane();
        searchField.setAlignment(Pos.CENTER_LEFT);
        searchField.setMaxWidth(Double.MAX_VALUE);
        searchField.getChildren().add(cachedInput);
        Node searchIcon = createSearchIcon();
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 16));
        searchField.getChildren().add(searchIcon);

        cachedFilterRow = new FlowPane();
        cachedFilterRow.setHgap(8);
        cachedFilterRow.setVgap(8);
        cachedFilterRow.setPrefWrapLength(350);

        String[] filters = {"All", "Short Read", "Quick Guide", "Long Read"};
        for (String filter : filters) {
            cachedFilterRow.getChildren().add(createFilterChip(filter));
        }

        cachedResultsBox = new VBox(12);

        SEARCH_DEBOUNCE.setOnFinished(e -> runSearch());
        cachedInput.textProperty().addListener((obs, oldValue, newValue) -> SEARCH_DEBOUNCE.playFromStart());

        content.getChildren().addAll(title, searchField, cachedFilterRow, cachedResultsBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: " + PAGE_BG_HEX + "; -fx-background: " + PAGE_BG_HEX + ";");

        cachedRoot = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        cachedRoot.setStyle("-fx-background-color: " + PAGE_BG_HEX + ";");

        runSearch();
        return cachedRoot;
    }

    private static Button createFilterChip(String filter) {
        Button chip = new Button(filter);
        chip.setMinHeight(42);
        chip.setPrefHeight(42);
        chip.setStyle(getFilterChipStyle(filter.equals(selectedFilter)));
        chip.setTextFill(Color.web(filter.equals(selectedFilter) ? GREEN_HEX : MUTED_HEX));
        chip.setFont(Appearance.font(15));
        chip.setOnAction(e -> {
            selectedFilter = filter;
            refreshFilterStyles();
            runSearch();
        });
        return chip;
    }

    private static void refreshFilterStyles() {
        if (cachedFilterRow == null) {
            return;
        }
        for (Node child : cachedFilterRow.getChildren()) {
            if (child instanceof Button button) {
                boolean selected = button.getText().equals(selectedFilter);
                button.setStyle(getFilterChipStyle(selected));
                button.setTextFill(Color.web(selected ? GREEN_HEX : MUTED_HEX));
            }
        }
    }

    private static String getFilterChipStyle(boolean selected) {
        return "-fx-background-color: white;" +
                "-fx-border-color: " + (selected ? GREEN_HEX : "#DDDDD7") + ";" +
                "-fx-border-width: " + (selected ? "2" : "1.2") + ";" +
                "-fx-background-radius: 999;" +
                "-fx-border-radius: 999;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 0 18 0 18;";
    }

    private static void runSearch() {
        if (cachedResultsBox == null) {
            return;
        }

        String keyword = cachedInput == null || cachedInput.getText() == null ? "" : cachedInput.getText().trim();
        List<Article> results = keyword.isEmpty()
                ? new ArrayList<>(ArticleLibrary.getAllArticles())
                : new ArrayList<>(Search.searchArticles(keyword));

        results.removeIf(article -> !matchesFilter(article, selectedFilter));

        cachedResultsBox.getChildren().clear();
        if (results.isEmpty()) {
            Label empty = new Label("No articles found.");
            empty.setFont(Appearance.font(16));
            empty.setTextFill(Color.web(MUTED_HEX));
            cachedResultsBox.getChildren().add(empty);
            return;
        }

        for (Article article : results) {
            cachedResultsBox.getChildren().add(createArticleCard(article, keyword));
        }
    }

    private static boolean matchesFilter(Article article, String filter) {
        if ("All".equals(filter)) {
            return true;
        }
        String readType = article.getReadType();
        return readType != null && readType.equalsIgnoreCase(filter);
    }

    private static Node createArticleCard(Article article, String keyword) {
        HBox panel = new HBox(16);
        panel.setAlignment(Pos.TOP_LEFT);
        panel.setPadding(new Insets(20));
        panel.setMaxWidth(Double.MAX_VALUE);
        panel.setCursor(Cursor.HAND);
        panel.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: rgba(7,57,60,0.12);" +
                "-fx-border-radius: 18;" +
                "-fx-background-radius: 18;"
        );
        panel.setOnMouseClicked(e -> PineconeUI.openArticle(article));

        javafx.scene.image.ImageView thumb = loadArticleImage(article.getImagePath(), 80, 80);

        HBox header = new HBox(12);
        header.setAlignment(Pos.TOP_LEFT);
        header.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(ellipsize(cleanTitle(article.getTitle()), 42));
        title.setFont(Appearance.boldFont(19));
        title.setTextFill(Color.web(TEXT_HEX));
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setMaxHeight(54);
        title.setTextOverrun(javafx.scene.control.OverrunStyle.ELLIPSIS);
        HBox.setHgrow(title, Priority.ALWAYS);

        Label ageLabel = new Label(getArticleAgeLabel(article));
        ageLabel.setFont(Appearance.font(14));
        ageLabel.setTextFill(Color.web(MUTED_HEX));
        ageLabel.setMinWidth(Region.USE_PREF_SIZE);
        ageLabel.setMaxWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer, ageLabel);

        Node descriptionNode = createDescriptionNode(article, keyword);
        Label readType = new Label(article.getReadType() == null || article.getReadType().isBlank() ? "Short Read" : article.getReadType());
        readType.setFont(Appearance.boldFont(13));
        readType.setTextFill(Color.web(MUTED_HEX));
        readType.setPadding(new Insets(4, 14, 4, 14));
        readType.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 999;");

        VBox textCol = new VBox(10);
        textCol.setAlignment(Pos.TOP_LEFT);
        textCol.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(textCol, Priority.ALWAYS);
        textCol.getChildren().addAll(header, descriptionNode, readType);

        panel.getChildren().addAll(thumb, textCol);

        return panel;
    }

    private static Node createDescriptionNode(Article article, String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            TextFlow snippet = createSnippetFlow(article, keyword);
            if (snippet != null) {
                return snippet;
            }
        }

        Label desc = new Label(article.getShortDescription());
        desc.setFont(Appearance.font(17));
        desc.setTextFill(Color.web(MUTED_HEX));
        desc.setWrapText(true);
        desc.setMaxWidth(Double.MAX_VALUE);
        desc.setPrefWidth(0);
        desc.setText(ellipsize(desc.getText(), 72));
        return desc;
    }

    private static javafx.scene.image.ImageView loadArticleImage(String imagePath, double width, double height) {
        javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView();
        iv.setFitWidth(width);
        iv.setFitHeight(height);
        iv.setPreserveRatio(false);
        iv.setSmooth(true);
        try {
            if (imagePath != null && !imagePath.isBlank()) {
                javafx.scene.image.Image img = new javafx.scene.image.Image(Config.BACKEND_URL + imagePath, true);
                iv.setImage(img);
            } else {
                try (InputStream fallbackStream = SearchUI.class.getResourceAsStream("/images/SPOILER_1773330052238.png")) {
                    if (fallbackStream != null) {
                        iv.setImage(new javafx.scene.image.Image(fallbackStream));
                    }
                }
            }
        } catch (Exception ignored) {
            try (InputStream fallbackStream = SearchUI.class.getResourceAsStream("/images/SPOILER_1773330052238.png")) {
                if (fallbackStream != null) {
                    iv.setImage(new javafx.scene.image.Image(fallbackStream));
                }
            } catch (IOException ignoredToo) {
            }
        }
        iv.setStyle("-fx-background-radius: 18;");
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(24);
        clip.setArcHeight(24);
        iv.setClip(clip);
        return iv;
    }

    private static String ellipsize(String text, int maxChars) {
        if (text == null || text.isBlank() || text.length() <= maxChars) {
            return text == null ? "" : text;
        }
        return text.substring(0, Math.max(0, maxChars - 3)).trim() + "...";
    }

    private static String cleanTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Untitled";
        }
        return title.replaceFirst("\\s*\\(Entry \\d+\\)$", "");
    }

    private static String getArticleAgeLabel(Article article) {
        LocalDateTime date = article.getPublishedAt() != null ? article.getPublishedAt() : article.getCreatedAt();
        if (date == null) {
            return "";
        }
        long weeks = Math.max(1, ChronoUnit.WEEKS.between(date.toLocalDate(), LocalDate.now()));
        return weeks + "w";
    }

    private static TextFlow createSnippetFlow(Article article, String keyword) {
        String searchTerm = keyword == null ? "" : keyword.trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            return null;
        }

        String content = "";
        if (article.getFullContent() != null && article.getFullContent().toLowerCase().contains(searchTerm)) {
            content = article.getFullContent();
        } else if (article.getShortDescription() != null && article.getShortDescription().toLowerCase().contains(searchTerm)) {
            content = article.getShortDescription();
        } else if (article.getTitle() != null && article.getTitle().toLowerCase().contains(searchTerm)) {
            content = article.getTitle();
        } else if (article.getAuthor() != null && article.getAuthor().toLowerCase().contains(searchTerm)) {
            content = article.getAuthor();
        }

        int index = content.toLowerCase().indexOf(searchTerm);
        if (index == -1) {
            return null;
        }

        int window = 34;
        int start = Math.max(0, index - window);
        int end = Math.min(content.length(), index + searchTerm.length() + window);

        String before = content.substring(start, index);
        String match = content.substring(index, index + searchTerm.length());
        String after = content.substring(index + searchTerm.length(), end);

        if (start > 0) {
            before = "..." + before;
        }
        if (end < content.length()) {
            after = after + "...";
        }

        before = before.replaceAll("\\s+", " ");
        match = match.replaceAll("\\s+", " ");
        after = after.replaceAll("\\s+", " ");

        Text beforeText = new Text(before);
        beforeText.setFill(Color.web(TEXT_HEX));
        beforeText.setStyle("-fx-font-size: " + Appearance.scaledSize(12) + "px;");

        Text matchText = new Text(match);
        matchText.setFill(Color.web(TEXT_HEX));
        matchText.setStyle("-fx-font-size: " + Appearance.scaledSize(12) + "px; -fx-font-weight: bold;");

        Text afterText = new Text(after);
        afterText.setFill(Color.web(TEXT_HEX));
        afterText.setStyle("-fx-font-size: " + Appearance.scaledSize(12) + "px;");

        TextFlow flow = new TextFlow(beforeText, matchText, afterText);
        flow.setMaxWidth(Double.MAX_VALUE);
        return flow;
    }

    private static Node createSearchIcon() {
        StackPane box = new StackPane();
        box.setMinSize(24, 24);
        box.setPrefSize(24, 24);
        box.setMaxSize(24, 24);

        Circle lens = new Circle(9);
        lens.setFill(Color.TRANSPARENT);
        lens.setStroke(Color.web(MUTED_HEX));
        lens.setStrokeWidth(2.2);
        lens.setCenterX(10);
        lens.setCenterY(10);

        Line handle = new Line(17, 17, 23, 23);
        handle.setStroke(Color.web(MUTED_HEX));
        handle.setStrokeWidth(2.2);

        javafx.scene.layout.Pane drawing = new javafx.scene.layout.Pane(lens, handle);
        drawing.setMinSize(24, 24);
        drawing.setPrefSize(24, 24);
        drawing.setMaxSize(24, 24);
        box.getChildren().add(drawing);
        return box;
    }
}
