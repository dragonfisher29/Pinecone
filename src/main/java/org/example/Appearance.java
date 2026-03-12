package org.example;

import javafx.scene.paint.Color;

public class Appearance {
    public static final String BACKGROUND_HEX = "#E0FBFC";
    public static final String ACCENT_HEX = "#77966D";
    public static final String PRIMARY_HEX = "#07393C";

    public static final Color BACKGROUND = Color.web(BACKGROUND_HEX);
    public static final Color ACCENT = Color.web(ACCENT_HEX);
    public static final Color PRIMARY = Color.web(PRIMARY_HEX);

    public static String pageBackgroundStyle() {
        return "-fx-background-color: " + BACKGROUND_HEX + ";";
    }

    public static String scrollPaneStyle() {
        return "-fx-background-color: " + BACKGROUND_HEX + "; -fx-background: " + BACKGROUND_HEX + ";";
    }

    public static String navStyle() {
        return "-fx-background-color: " + BACKGROUND_HEX + "; -fx-border-color: " + ACCENT_HEX + "; -fx-border-width: 1 0 0 0;";
    }

    public static String dividerStyle() {
        return "-fx-background-color: rgba(7,57,60,0.12);";
    }

    public static String cardStyle() {
        return "-fx-background-color: white; -fx-border-color: " + ACCENT_HEX + "; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 16;";
    }

    public static String subtleCardStyle() {
        return "-fx-background-color: white; -fx-border-color: rgba(7,57,60,0.15); -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 16;";
    }

    public static String primaryButtonStyle() {
        return "-fx-background-color: " + PRIMARY_HEX + ";" +
                "-fx-text-fill: " + BACKGROUND_HEX + ";" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 6;";
    }

    public static String accentButtonStyle() {
        return "-fx-background-color: " + ACCENT_HEX + ";" +
                "-fx-text-fill: " + PRIMARY_HEX + ";" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 6;";
    }
}
