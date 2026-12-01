package com.surviveai.ui;

import com.surviveai.map.MapLoader;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.render.ColorTheme;
import com.surviveai.render.GridRenderer;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameStatus;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Milestone 3: manual mode. Arrow keys / WASD move the player, R resets.
 * The UI only forwards input to {@link GameEngine} and redraws; all rules live in the engine.
 */
public class App extends Application {

    public static final String TITLE = "SURVIVE: AI";

    private GameEngine engine;
    private Canvas canvas;
    private Pane holder;
    private Label status;

    @Override
    public void start(Stage stage) {
        GameMap map = MapLoader.loadResource("/maps/level1.txt");
        engine = new GameEngine(map);

        Label title = new Label(TITLE + "  -  Level 1");
        title.setTextFill(ColorTheme.EXIT);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        title.setPadding(new Insets(8, 16, 8, 16));

        status = new Label();
        status.setTextFill(ColorTheme.TEXT);
        status.setStyle("-fx-font-size: 14px;");
        status.setPadding(new Insets(8, 16, 8, 16));

        canvas = new Canvas();
        holder = new Pane(canvas);
        holder.setBackground(Background.fill(ColorTheme.BACKGROUND));
        holder.widthProperty().addListener((o, a, b) -> redraw());
        holder.heightProperty().addListener((o, a, b) -> redraw());

        BorderPane root = new BorderPane();
        root.setTop(title);
        root.setCenter(holder);
        root.setBottom(status);
        root.setBackground(Background.fill(ColorTheme.PANEL));

        Scene scene = new Scene(root, 960, 680);
        scene.setOnKeyPressed(e -> {
            KeyCode k = e.getCode();
            switch (k) {
                case UP, W -> engine.tryMove(Direction.UP);
                case RIGHT, D -> engine.tryMove(Direction.RIGHT);
                case DOWN, S -> engine.tryMove(Direction.DOWN);
                case LEFT, A -> engine.tryMove(Direction.LEFT);
                case R -> engine.reset();
                default -> {
                    return;
                }
            }
            e.consume();
            redraw();
        });

        stage.setTitle(TITLE);
        stage.setScene(scene);
        stage.show();
        redraw();
    }

    private void redraw() {
        GameMap map = engine.map();
        double w = holder.getWidth();
        double h = holder.getHeight();
        if (w > 0 && h > 0) {
            double tile = GridRenderer.tileSizeFor(map, w, h);
            canvas.setWidth(map.width() * tile);
            canvas.setHeight(map.height() * tile);
            canvas.setLayoutX((w - canvas.getWidth()) / 2);
            canvas.setLayoutY((h - canvas.getHeight()) / 2);
            GridRenderer.draw(canvas.getGraphicsContext2D(), map, tile, engine.player());
        }
        String text = "Moves: " + engine.moves() + "    Arrows / WASD: move    R: reset";
        if (engine.status() == GameStatus.WON) {
            text = "You reached the exit in " + engine.moves() + " moves!    R: play again";
        }
        status.setText(text);
    }
}
