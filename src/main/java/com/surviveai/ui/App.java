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
            } else if (e.getCode() == javafx.scene.input.KeyCode.N) {
                session.sounds.toggleMute();
            } else if (menu != null) {
                menu.onKey(e);
            }
        });
        // A filter (not a handler) so a focused control can never swallow a key release and leave the hero walking.
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_RELEASED, e -> {
            if (game != null) {
                game.onKeyReleased(e);
            }
        });
        // Losing focus (alt-tab, dialogs) would also lose the release event: stop moving.
        stage.focusedProperty().addListener((o, was, now) -> {
            if (!now && game != null) {
                game.releaseAllKeys();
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
        session.sounds.stopAll();    // no loop survives a screen change; the next screen starts its own
        scene.setRoot(root);
    }

    private void showMenu() {
        swap(new StackPane());
        menu = new MainMenuView(session, this::showSelect, this::showGame, stage::close);
        scene.setRoot(menu);
        session.sounds.ambient(false);
    }

    private void showSelect() {
        swap(new StackPane());
        select = new CharacterSelectView(session, this::showMenu, this::showGame);
        scene.setRoot(select);
        session.sounds.ambient(false);
    }

    private void showGame() {
        swap(new StackPane());
        game = new GameView(session, this::showMenu, stylesheet);
        scene.setRoot(game);
    }
}
