package org.example;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class SearchUI {

	public static Node createSearchPage() {
		VBox root = new VBox(10);
		root.setPadding(new Insets(20));

		TextField input = new TextField();
		input.setPromptText("Type to search...");
		input.setPrefHeight(36);

		Button go = new Button("Go");
		go.setPrefHeight(36);

		VBox resultsBox = new VBox(8);

		Runnable doSearch = () -> {
			String keyword = input.getText();
			resultsBox.getChildren().clear();
			if (keyword == null || keyword.trim().isEmpty()) {
				resultsBox.getChildren().add(new Label("Enter a keyword and press Go"));
				return;
			}

			List<Article> results = Search.searchArticles(keyword);
			if (results.isEmpty()) {
				resultsBox.getChildren().add(new Label("No articles found for \"" + keyword + "\""));
				return;
			}

			for (Article a : results) {
				// each result is an article item that can be clicked
				HBox item = new HBox(8);
				item.setCursor(javafx.scene.Cursor.HAND);
				item.setOnMouseClicked(e -> {
					// uses main UI to show the article detail
					PineconeUI.openArticle(a);
				});

				Label title = new Label(a.getTitle() == null ? "(no title)" : a.getTitle());
				title.setStyle("-fx-font-weight: bold;");
				Label desc = new Label(a.getShortDescription() == null ? "" : a.getShortDescription());
				desc.setWrapText(true);
				HBox.setHgrow(desc, Priority.ALWAYS);
				item.getChildren().addAll(title, desc);
				resultsBox.getChildren().add(item);
			}
		};

		go.setOnAction(e -> doSearch.run());
		input.setOnAction(e -> doSearch.run());

		root.getChildren().addAll(input, go, resultsBox);
		return root;
	}

}
