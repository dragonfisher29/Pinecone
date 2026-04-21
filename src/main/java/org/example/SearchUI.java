package org.example;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.List;

public class SearchUI {

	// Cached data so that navigation away and back keeps input/results
	private static VBox cachedRoot;
	private static TextField cachedInput;
	private static VBox cachedResultsBox;

	public static void clearCache() {
		cachedRoot = null;
		cachedInput = null;
		cachedResultsBox = null;
	}

	public static Node createSearchPage() {
		if (cachedRoot != null) {
			return cachedRoot;
		}

		VBox root = new VBox(15);
		root.setPadding(new Insets(20));
		root.setStyle("-fx-background-color: " + Appearance.BACKGROUND_HEX + ";");

		HBox header = new HBox(10);
		header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
		header.setPadding(new Insets(20));
		Button backBtn = new Button("←");
		backBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(24) + "px;");
		backBtn.setOnAction(e -> PineconeUI.openPage("welcome"));
		Label titleLabel = new Label("Search");
		titleLabel.setFont(Appearance.boldFont(24));
		header.getChildren().addAll(backBtn, titleLabel);

		cachedInput = new TextField();
		cachedInput.setPromptText("Type to search...");
		cachedInput.setPrefHeight(36);

		Button go = new Button("Go");
		go.setPrefHeight(36);
		go.setStyle("-fx-background-color: " + Appearance.PRIMARY_HEX + "; -fx-text-fill: " + Appearance.BACKGROUND_HEX + "; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(14) + "px; -fx-font-weight: bold;");

		// Filter for read length
		javafx.scene.control.ComboBox<String> filterBox = new javafx.scene.control.ComboBox<>();
		filterBox.getItems().addAll("All", "Short read", "Long read");
		filterBox.setValue("All");
		filterBox.setPrefHeight(36);
		filterBox.setPrefWidth(72);
		filterBox.setStyle("-fx-background-color: white; -fx-border-color: " + Appearance.ACCENT_HEX + "; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: " + Appearance.scaledSize(14) + "px;");

		cachedResultsBox = new VBox(8);

		HBox searchBar = new HBox(8);
		searchBar.getChildren().addAll(cachedInput, go, filterBox);
		HBox.setHgrow(cachedInput, Priority.ALWAYS);

		Runnable doSearch = () -> {
			String keyword = cachedInput.getText();
			String filter = filterBox.getValue();
			cachedResultsBox.getChildren().clear();
			if (keyword == null || keyword.trim().isEmpty()) {
				cachedResultsBox.getChildren().add(new Label("Enter a keyword and press Go"));
				return;
			}

			List<Article> results = Search.searchArticles(keyword);
			if (!"All".equals(filter)) {
				boolean wantShort = filter.equals("Short read");
				results.removeIf(a -> {
					if (a.getReadType() == null) return true;
					return wantShort ? !a.getReadType().equalsIgnoreCase("Short read")
						: !a.getReadType().equalsIgnoreCase("Long read");
				});
			}
			if (results.isEmpty()) {
				cachedResultsBox.getChildren().add(new Label("No articles found for \"" + keyword + "\""));
				return;
			}

			for (Article a : results) {
				// The article constructed like title, bit of text, length
				VBox item = new VBox(4);
				item.setCursor(Cursor.HAND);
				item.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-border-color: " + Appearance.ACCENT_HEX + "; -fx-border-radius: 5; -fx-background-radius: 5;");
				item.setOnMouseClicked(e -> PineconeUI.openArticle(a));

				Label title = new Label(a.getTitle() == null ? "(no title)" : a.getTitle());
				title.setStyle("-fx-font-weight: bold;");
				title.setMaxWidth(Double.MAX_VALUE);
				title.setWrapText(true);

				Label wordCount = new Label(getWordCountLabel(a));
				wordCount.setStyle("-fx-font-size: " + Appearance.scaledSize(10) + "px; -fx-text-fill: gray; -fx-border-color: gray; -fx-border-radius: 10; -fx-padding: 2 6;");
				wordCount.setMinWidth(Region.USE_PREF_SIZE);
				wordCount.setMaxWidth(Region.USE_PREF_SIZE);

				Region spacer = new Region();
				HBox.setHgrow(spacer, Priority.ALWAYS);

				HBox titleRow = new HBox(10);
				titleRow.getChildren().addAll(title, spacer, wordCount);

				TextFlow snippet = createSnippetFlow(a, keyword);

				Label typeLabel = new Label(a.getReadType() == null ? "" : a.getReadType());
				typeLabel.setStyle("-fx-font-style: italic; -fx-text-fill: gray;");

				item.getChildren().addAll(titleRow, snippet, typeLabel);
				cachedResultsBox.getChildren().add(item);
			}
		};

		go.setOnAction(e -> doSearch.run());
		cachedInput.setOnAction(e -> doSearch.run());
		filterBox.setOnAction(e -> doSearch.run());

		root.getChildren().addAll(header, searchBar, cachedResultsBox);
		cachedRoot = root;
		return root;
	}

	private static String getWordCountLabel(Article article) {
		String text = article.getFullContent();
		if (text == null || text.isBlank()) {
			text = article.getShortDescription();
		}
		if (text == null || text.isBlank()) {
			return "";
		}
		String[] words = text.trim().split("\\s+");
		return words.length + " words";
	}

	// Text which contains first occurence of searched phrase
	private static TextFlow createSnippetFlow(Article article, String keyword) {
		String kwLower = keyword.toLowerCase();
		String content = "";
		if (article.getFullContent() != null && article.getFullContent().toLowerCase().contains(kwLower)) {
			content = article.getFullContent();
		} else if (article.getShortDescription() != null && article.getShortDescription().toLowerCase().contains(kwLower)) {
			content = article.getShortDescription();
		} else if (article.getTitle() != null && article.getTitle().toLowerCase().contains(kwLower)) {
			content = article.getTitle();
		} else if (article.getAuthor() != null && article.getAuthor().toLowerCase().contains(kwLower)) {
			content = article.getAuthor();
		}

		int idx = content.toLowerCase().indexOf(kwLower);
		if (idx == -1) {
			return new TextFlow(new Text(""));
		}

		int window = 30;
		int start = Math.max(0, idx - window);
		int end = Math.min(content.length(), idx + keyword.length() + window);

		String before = content.substring(start, idx);
		String match = content.substring(idx, idx + keyword.length());
		String after = content.substring(idx + keyword.length(), end);
		if (start > 0) {
			before = "..." + before;
		}
		if (end < content.length()) {
			after = after + "...";
		}

		// make sure text snippet is single line
		before = before.replaceAll("\\s+", " ");
		match = match.replaceAll("\\s+", " ");
		after = after.replaceAll("\\s+", " ");

		Text t1 = new Text(before);
		Text t2 = new Text(match);
		t2.setStyle("-fx-font-weight: bold;");
		Text t3 = new Text(after);

		TextFlow flow = new TextFlow(t1, t2, t3);
		flow.setMaxWidth(Double.MAX_VALUE);
		return flow;
	}

}
