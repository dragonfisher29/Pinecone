package org.example;

import java.io.InputStream;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;


public class AppearanceUI {

    private static final String BG_HEX = "#F7F7F4";
    private static final String TEXT_HEX = "#111214";
    private static final String MUTED_HEX = "#707789";
    private static final String GREEN_HEX = "#1bb353";
    private static final String BORDER_HEX = "#E8E8E5";

    public static Node createAppearancePage(Runnable backAction) {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: " + BG_HEX + ";");

        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 18, 18, 18));

        Button backButton = createBackButton();
        backButton.setOnAction(e -> {
            if (backAction != null) {
                backAction.run();
            }
        });

        Label title = new Label("Appearance");
        title.setFont(Font.font("Arial", FontWeight.BLACK, Appearance.scaledSize(31)));
        title.setTextFill(Color.web(TEXT_HEX));
        title.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(backButton, title, spacer);
        page.setTop(header);

        VBox content = new VBox(22);
        content.setPadding(new Insets(8, 18, 24, 18));

        VBox infoCard = createSurfaceCard(28);
        Label heading = new Label("Text size");
        heading.setFont(Appearance.boldFont(20));
        heading.setTextFill(Color.web(TEXT_HEX));
        heading.setWrapText(true);

        Label subheading = new Label("Increase the text size to make app content easier to read.");
        subheading.setFont(Appearance.font(17));
        subheading.setTextFill(Color.web(MUTED_HEX));
        subheading.setWrapText(true);
        subheading.setLineSpacing(4);

        int savedSize = Appearance.getFontSize();
        Slider fontSizeSlider = new Slider(12, 30, savedSize);
        fontSizeSlider.setShowTickMarks(true);
        fontSizeSlider.setShowTickLabels(true);
        fontSizeSlider.setMajorTickUnit(4);
        fontSizeSlider.setMinorTickCount(1);
        fontSizeSlider.setBlockIncrement(1);
        fontSizeSlider.setSnapToTicks(true);

        Label fontValueLabel = new Label(savedSize + " pt");
        fontValueLabel.setFont(Appearance.boldFont(15));
        fontValueLabel.setTextFill(Color.web(TEXT_HEX));

        HBox sliderBox = new HBox(12);
        sliderBox.setAlignment(Pos.CENTER_LEFT);
        sliderBox.getChildren().addAll(fontSizeSlider, fontValueLabel);
        HBox.setHgrow(fontSizeSlider, Priority.ALWAYS);

        infoCard.getChildren().addAll(heading, subheading, sliderBox);

        VBox previewCard = createSurfaceCard(28);
        Label previewLabel = new Label("Preview");
        previewLabel.setFont(Appearance.boldFont(18));
        previewLabel.setTextFill(Color.web(MUTED_HEX));
        Label previewText = new Label("Adjust the slider above and see the font size here update immediately");
        previewText.setWrapText(true);
        previewText.setFont(Font.font("Arial", savedSize));
        previewText.setTextFill(Color.web(TEXT_HEX));
        previewText.setStyle("-fx-background-color: #F7F7F5; -fx-border-color: " + BORDER_HEX + "; -fx-border-radius: 18; -fx-background-radius: 18; -fx-padding: 18;");
        previewText.setMaxWidth(Double.MAX_VALUE);
        previewCard.getChildren().addAll(previewLabel, previewText);

        Button applyButton = new Button("Apply");
        applyButton.setStyle(
                "-fx-background-color: " + GREEN_HEX + ";" +
                "-fx-text-fill: " + TEXT_HEX + ";" +
                "-fx-font-size: " + Appearance.scaledSize(16) + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 999;" +
                "-fx-cursor: hand;"
        );
        applyButton.setMinHeight(58);
        applyButton.setMaxWidth(Double.MAX_VALUE);

        Button resetButton = new Button("Reset to default");
        resetButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + GREEN_HEX + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 999;" +
                "-fx-background-radius: 999;" +
                "-fx-text-fill: " + GREEN_HEX + ";" +
                "-fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(16) + "px; -fx-font-weight: bold;"
        );
        resetButton.setMinHeight(58);
        resetButton.setMaxWidth(Double.MAX_VALUE);

        fontSizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int size = newVal.intValue();
            fontValueLabel.setText(size + " pt");
            previewText.setFont(Font.font("Arial", size));
        });

        applyButton.setOnAction(e -> {
            int size = (int) fontSizeSlider.getValue();
            Appearance.setFontSize(size);
            SearchUI.clearCache();
            PineconeUI.refreshCurrentPage();
        });

        resetButton.setOnAction(e -> {
            fontSizeSlider.setValue(16);
        });

        content.getChildren().addAll(infoCard, previewCard, applyButton, resetButton);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: " + BG_HEX + "; -fx-background: " + BG_HEX + ";");

        page.setCenter(scrollPane);

        return page;
    }

    private static VBox createSurfaceCard(double padding) {
        VBox card = new VBox(18);
        card.setPadding(new Insets(padding));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + BORDER_HEX + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;"
        );
        return card;
    }

    private static Button createBackButton() {
        Button btn = new Button();
        btn.setMinSize(40, 40);
        btn.setPrefSize(40, 40);
        btn.setMaxSize(40, 40);
        btn.setAlignment(Pos.CENTER);
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

        Node graphic = null;
        try (InputStream is = AppearanceUI.class.getResourceAsStream("/icons/arrow.png")) {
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
            arrow.setTextFill(Color.web(TEXT_HEX));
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
}
