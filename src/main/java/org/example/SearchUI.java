package org.example;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class SearchUI {

	public static Node createSearchPage() {
		VBox root = new VBox(10);
		root.setPadding(new Insets(20));

		TextField input = new TextField();
		input.setPromptText("Type to search...");
		input.setPrefHeight(36);

		Button go = new Button("Go");
		go.setPrefHeight(36);

		root.getChildren().addAll(input, go);
		return root;
	}

}
