package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;


public class AppearanceUI {

    public static Node createAppearancePage(Runnable backAction) {
        BorderPane page = new BorderPane();
        page.setStyle(Appearance.pageBackgroundStyle());

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));

        Button backButton = new Button("←");
        backButton.setFont(Appearance.boldFont(20));
        backButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        backButton.setOnAction(e -> {
            if (backAction != null) {
                backAction.run();
            }
        });

        Label title = new Label("Appearance");
        title.setFont(Appearance.boldFont(24));
        title.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(backButton, title, spacer);
        page.setTop(header);

        // Content
        VBox content = new VBox(16);
        content.setPadding(new Insets(16));

        Label heading = new Label("Change Font Size");
        heading.setFont(Appearance.boldFont(18));
        heading.setWrapText(true);

        Label subheading = new Label("Increase the text size to make app content easier to read.");
        subheading.setFont(Appearance.font(14));
        subheading.setWrapText(true);

        int savedSize = Appearance.getFontSize();
        Slider fontSizeSlider = new Slider(12, 30, savedSize);
        fontSizeSlider.setShowTickMarks(true);
        fontSizeSlider.setShowTickLabels(true);
        fontSizeSlider.setMajorTickUnit(4);
        fontSizeSlider.setMinorTickCount(1);
        fontSizeSlider.setBlockIncrement(1);
        fontSizeSlider.setSnapToTicks(true);

        Label fontValueLabel = new Label(savedSize + " pt");
        fontValueLabel.setFont(Appearance.boldFont(14));

        HBox sliderBox = new HBox(12);
        sliderBox.setAlignment(Pos.CENTER_LEFT);
        sliderBox.getChildren().addAll(fontSizeSlider, fontValueLabel);
        HBox.setHgrow(fontSizeSlider, Priority.ALWAYS);

        Label previewLabel = new Label("Preview");
        previewLabel.setFont(Appearance.boldFont(16));
        previewLabel.setWrapText(true);

        Separator separator = new Separator();

        Label previewText = new Label("Adjust the slider above and see the font size here update immediately");
        previewText.setWrapText(true);
        previewText.setFont(Font.font("Arial", savedSize));
        previewText.setStyle("-fx-background-color: white; -fx-border-color: rgba(7,57,60,0.15); -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12;");
        previewText.setMaxWidth(Double.MAX_VALUE);

        Button applyButton = new Button("Apply");
        applyButton.setStyle(Appearance.primaryButtonStyle() + " -fx-font-size: " + Appearance.scaledSize(14) + "px;");
        applyButton.setMaxWidth(Double.MAX_VALUE);

        Button resetButton = new Button("Reset to default");
        resetButton.setStyle("-fx-background-color: transparent; -fx-border-color: " + Appearance.PRIMARY_HEX + "; -fx-border-radius: 6; -fx-background-radius: 6; -fx-text-fill: " + Appearance.PRIMARY_HEX + "; -fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(14) + "px;");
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

        content.getChildren().addAll(heading, subheading, sliderBox, previewLabel, separator, previewText, applyButton, resetButton);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(Appearance.scrollPaneStyle());

        page.setCenter(scrollPane);

        return page;
    }
}

