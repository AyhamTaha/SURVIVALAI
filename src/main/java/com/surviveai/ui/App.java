package com.surviveai.ui;

import com.surviveai.character.CharacterStyle;
import com.surviveai.character.Characters;
import com.surviveai.level.Level;
import com.surviveai.level.Levels;
import com.surviveai.metrics.BenchmarkRunner;
import com.surviveai.metrics.ComparisonReport;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.render.Art;
import com.surviveai.render.ColorTheme;
import com.surviveai.render.GridRenderer;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameStatus;
import com.surviveai.rules.MoveResult;
import com.surviveai.rules.PathPreview;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ChoiceBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Game screen: manual mode (arrows / WASD, R reset) plus the optional AI panel (Tab) that visualizes
 * BFS / DFS / Greedy / A* and can walk the character along the found path.
 * The UI only forwards input to {@link GameEngine} and redraws; all rules live in the engine.
 */
public class App extends Application {

    public static final String TITLE = "SURVIVE: AI";

    private static final double WALK_STEP_MILLIS = 110;

    private GameEngine engine;
    private Level level;
    private String stylesheet;
    private Canvas canvas;
    private Pane holder;
    private Label status;
    private AiPanel aiPanel;
    private ToggleButton aiToggle;
    private Timeline walk;
    private ProgressBar energyBar;
    private Label energyText;
    private Label foodText;
    private Art art;
    private CharacterStyle style;
    private Direction facing = Direction.DOWN;
    private Position lastPlayer;
    private ImageView portrait;

    @Override
    public void start(Stage stage) {
        stylesheet = getClass().getResource("/css/game.css").toExternalForm();
        level = Levels.all().get(0);
        engine = level.newEngine();
        lastPlayer = engine.player();
        try {
            art = Art.load();
        } catch (IOException | RuntimeException e) {
            System.err.println("Pixel art unavailable, using the flat prototype look: " + e.getMessage());
            art = null;
        }
        List<CharacterStyle> styles = Characters.available();
        style = styles.size() > 1 ? styles.get(1) : styles.get(0); // first team character if present
        portrait = new ImageView();
        portrait.setFitWidth(40);
        portrait.setFitHeight(40);
        portrait.setSmooth(false);
        ChoiceBox<String> heroBox = new ChoiceBox<>();
        for (CharacterStyle s : styles) {
            heroBox.getItems().add(s.name());
        }
        heroBox.getSelectionModel().select(styles.indexOf(style));
        heroBox.setFocusTraversable(false);
        heroBox.getSelectionModel().selectedIndexProperty().addListener((o, a, b) -> {
            style = styles.get(b.intValue());
            updatePortrait();
            redraw();
        });
        updatePortrait();

        Label title = new Label(TITLE);
        title.getStyleClass().add("title");
        ChoiceBox<String> levelBox = new ChoiceBox<>();
        for (Level l : Levels.all()) {
            levelBox.getItems().add(l.name());
        }
        levelBox.getSelectionModel().select(0);
        levelBox.setFocusTraversable(false);
        levelBox.getSelectionModel().selectedIndexProperty().addListener((o, a, b) -> chooseLevel(b.intValue()));
        aiToggle = new ToggleButton("AI panel (Tab)");
        aiToggle.setSelected(true);
        aiToggle.setFocusTraversable(false);
        aiToggle.setOnAction(e -> setPanelVisible(aiToggle.isSelected()));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label energyLabel = new Label("Energy");
        energyLabel.getStyleClass().add("hint");
        energyBar = new ProgressBar(1);
        energyBar.setPrefWidth(170);
        energyText = new Label();
        energyText.getStyleClass().add("hint");
        foodText = new Label();
        foodText.getStyleClass().add("hint");
        HBox top = new HBox(12, title, levelBox, portrait, heroBox, spacer, energyLabel, energyBar, energyText,
                foodText, aiToggle);
        top.getStyleClass().add("top-bar");
        top.setPadding(new Insets(8, 16, 8, 16));
        top.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        status = new Label();
        status.getStyleClass().add("hint");
        status.setPadding(new Insets(8, 16, 8, 16));

        canvas = new Canvas();
        holder = new Pane(canvas);
        holder.setBackground(Background.fill(ColorTheme.BACKGROUND));
        holder.widthProperty().addListener((o, a, b) -> redraw());
        holder.heightProperty().addListener((o, a, b) -> redraw());

        aiPanel = new AiPanel(() -> engine, this::redraw, this::startWalk, this::compareAlgorithms);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");
        root.setTop(top);
        root.setCenter(holder);
        root.setRight(aiPanel);
        root.setBottom(status);

        Scene scene = new Scene(root, 1240, 720);
        scene.getStylesheets().add(stylesheet);
        scene.setOnKeyPressed(this::onKey);

        stage.setTitle(TITLE);
        stage.setScene(scene);
        stage.show();
        redraw();
    }

    private void onKey(KeyEvent e) {
        KeyCode k = e.getCode();
        Direction move = switch (k) {
            case UP, W -> Direction.UP;
            case RIGHT, D -> Direction.RIGHT;
            case DOWN, S -> Direction.DOWN;
            case LEFT, A -> Direction.LEFT;
            default -> null;
        };
        if (move != null) {
            stopWalk();
            if (engine.tryMove(move) == MoveResult.MOVED) {
                aiPanel.invalidate(); // the plan started from the old cell, so it is outdated
            }
        } else if (k == KeyCode.R) {
            stopWalk();
            engine.reset();
            facing = Direction.DOWN;
            lastPlayer = engine.player();
            aiPanel.invalidate();
        } else if (k == KeyCode.TAB) {
            aiToggle.setSelected(!aiToggle.isSelected());
            setPanelVisible(aiToggle.isSelected());
        } else {
            return;
        }
        e.consume();
        redraw();
    }

    private void updatePortrait() {
        portrait.setImage(art == null ? null : art.hero(style, Direction.DOWN, 0));
    }

    private void chooseLevel(int index) {
        stopWalk();
        level = Levels.all().get(index);
        engine = level.newEngine();
        facing = Direction.DOWN;
        lastPlayer = engine.player();
        aiPanel.invalidate();
        redraw();
    }

    /** Results screen: all four algorithms on the same problem, from the player's cell to the exit. */
    private void compareAlgorithms() {
        GameMap map = engine.map();
        GridSearchProblem problem = new GridSearchProblem(map, engine.player(), map.exit());
        ComparisonReport report = new BenchmarkRunner().run(problem, SearchAlgorithms.all());
        Map<String, String> checks = new HashMap<>();
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            SearchResult<Position> r = algo.search(problem);
            if (!r.found()) {
                checks.put(algo.name(), "no path");
                continue;
            }
            PathPreview p = engine.preview(r.path());
            checks.put(algo.name(), switch (p.status()) {
                case WON -> "survives, " + p.energyLeft() + " energy left";
                case LOST -> "runs out after " + p.movesMade() + " moves";
                case PLAYING -> "-";
            });
        }
        Position s = engine.player();
        Position e = map.exit();
        ResultsWindow.show(level.name() + ": from (" + s.x() + ", " + s.y() + ") to (" + e.x() + ", " + e.y() + ")"
                + "   energy " + engine.energy() + " / " + engine.maxEnergy(), report, checks, stylesheet);
    }

    private void setPanelVisible(boolean visible) {
        if (!visible) {
            aiPanel.pause();
        }
        aiPanel.setVisible(visible);
        aiPanel.setManaged(visible);
        redraw();
    }

    /** Autonomous mode: the character follows the path found by the selected algorithm. */
    private void startWalk(List<Position> path) {
        stopWalk();
        if (path.isEmpty() || !path.get(0).equals(engine.player())) {
            return;
        }
        int[] next = {1};
        walk = new Timeline(new KeyFrame(Duration.millis(WALK_STEP_MILLIS), ev -> {
            if (next[0] >= path.size()) {
                stopWalk();
                return;
            }
            Direction d = Direction.between(engine.player(), path.get(next[0]));
            if (d == null || engine.tryMove(d) != MoveResult.MOVED) {
                stopWalk();
            }
            next[0]++;
            redraw();
        }));
        walk.setCycleCount(path.size() - 1);
        walk.play();
    }

    private void stopWalk() {
        if (walk != null) {
            walk.stop();
            walk = null;
        }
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
            var overlay = aiPanel.isVisible() ? aiPanel.snapshot() : null;
            Position now = engine.player();
            if (!now.equals(lastPlayer)) {
                Direction d = Direction.between(lastPlayer, now);
                if (d != null) {
                    facing = d;
                }
                lastPlayer = now;
            }
            Image hero = art == null ? null : art.hero(style, facing, engine.moves());
            GridRenderer.draw(canvas.getGraphicsContext2D(), map, tile, now, overlay,
                    engine.consumedFood(), art, hero);
        }
        updateHud();
    }

    private void updateHud() {
        double fraction = engine.energy() / (double) engine.maxEnergy();
        energyBar.setProgress(Math.max(0, fraction));
        String color = fraction > 0.5 ? "#6bbf59" : fraction > 0.25 ? "#f2c14e" : "#e94f37";
        energyBar.setStyle("-fx-accent: " + color + ";");
        energyText.setText(engine.energy() + " / " + engine.maxEnergy());
        foodText.setText("Food eaten: " + engine.foodEaten());

        String text = "Moves: " + engine.moves() + "    Arrows / WASD: move    R: reset    Tab: AI panel";
        if (engine.status() == GameStatus.WON) {
            text = "You reached the exit in " + engine.moves() + " moves with " + engine.energy()
                    + " energy left!    R: play again";
        } else if (engine.status() == GameStatus.LOST) {
            text = "Out of energy after " + engine.moves() + " moves. Food restores energy.    R: try again";
        }
        status.setText(text);
    }
}
