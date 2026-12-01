package com.surviveai.ui;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Milestone 1 smoke window. Replaced by the real main menu in later milestones. */
public class App extends Application {

    public static final String TITLE = "SURVIVE: AI";

    @Override
    public void start(Stage stage) {
        Label label = new Label(TITLE);
        label.setStyle("-fx-font-size: 32px; -fx-text-fill: #f2c14e;");
        StackPane root = new StackPane(label);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #23262e;");
        stage.setTitle(TITLE);
        stage.setScene(new Scene(root, 960, 640));
        stage.show();
    }
}
