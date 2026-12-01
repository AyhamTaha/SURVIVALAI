package com.surviveai.ui;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Application shell: main menu -> survivor selection -> game. Each screen is a view; this class only swaps them.
 * Game rules, search and rendering live in their own packages and know nothing about these screens.
 */
public class App extends Application {

    public static final String TITLE = "SURVIVE: AI";

    private final Session session = new Session();
    private Scene scene;
    private String stylesheet;
    private Stage stage;
    private GameView game;
    private MainMenuView menu;
    private CharacterSelectView select;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stylesheet = getClass().getResource("/css/game.css").toExternalForm();
        scene = new Scene(new StackPane(), 1320, 780);
        scene.getStylesheets().add(stylesheet);
        scene.setOnKeyPressed(e -> {
            if (game != null) {
                game.onKey(e);
            }
        });
        scene.setOnKeyReleased(e -> {
            if (game != null) {
                game.onKeyReleased(e);
            }
        });
        stage.setTitle(TITLE);
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        showMenu();
        stage.show();
    }

    private void swap(Parent root) {
        if (menu != null) { menu.stop(); menu = null; }
        if (select != null) { select.stop(); select = null; }
        if (game != null) { game.stop(); game = null; }
        scene.setRoot(root);
    }

    private void showMenu() {
        swap(new StackPane());
        menu = new MainMenuView(session, this::showSelect, this::showGame, stage::close);
        scene.setRoot(menu);
    }

    private void showSelect() {
        swap(new StackPane());
        select = new CharacterSelectView(session, this::showMenu, this::showGame);
        scene.setRoot(select);
    }

    private void showGame() {
        swap(new StackPane());
        game = new GameView(session, this::showMenu, stylesheet);
        scene.setRoot(game);
    }
}
