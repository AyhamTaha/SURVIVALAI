package com.surviveai.ui;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.render.ColorTheme;
import com.surviveai.render.GridRenderer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/** Milestone 2: shows the first level on a resizable Canvas. Menu and controls come later. */
public class App extends Application {

    public static final String TITLE = "SURVIVE: AI";

    @Override
    public void start(Stage stage) {
        GameMap map = MapLoader.loadResource("/maps/level1.txt");

        Label title = new Label(TITLE + "  -  Level 1");
        title.setTextFill(ColorTheme.EXIT);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        title.setPadding(new Insets(8, 16, 8, 16));

        Canvas canvas = new Canvas();
        Pane holder = new Pane(canvas);
        Runnable redraw = () -> {
            double w = holder.getWidth();
            double h = holder.getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            double tile = GridRenderer.tileSizeFor(map, w, h);
            canvas.setWidth(map.width() * tile);
            canvas.setHeight(map.height() * tile);
            canvas.setLayoutX((w - canvas.getWidth()) / 2);
            canvas.setLayoutY((h - canvas.getHeight()) / 2);
            GridRenderer.draw(canvas.getGraphicsContext2D(), map, tile);
        };
        holder.widthProperty().addListener((o, a, b) -> redraw.run());
        holder.heightProperty().addListener((o, a, b) -> redraw.run());

        BorderPane root = new BorderPane();
        root.setTop(title);
        root.setCenter(holder);
        root.setBackground(javafx.scene.layout.Background.fill(ColorTheme.PANEL));
        holder.setBackground(javafx.scene.layout.Background.fill(ColorTheme.BACKGROUND));

        stage.setTitle(TITLE);
        stage.setScene(new Scene(root, 960, 640));
        stage.show();
    }
}
