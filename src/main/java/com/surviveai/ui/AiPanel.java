package com.surviveai.ui;

import com.surviveai.model.Position;
import com.surviveai.playback.PlaybackSnapshot;
import com.surviveai.playback.SearchNarrator;
import com.surviveai.playback.SearchPlayback;
import com.surviveai.render.ColorTheme;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.PathPreview;
import com.surviveai.rules.SafePlanner;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import javafx.animation.AnimationTimer;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Optional in-game panel that lets the viewer watch a search algorithm think: choose an algorithm,
 * run / pause / step / step back / reset, and read live metrics. It plans from the player's current
 * cell to the exit and only reads game state; the search code is untouched.
 */
public final class AiPanel extends VBox {

    private static final List<SearchAlgorithm> ALGORITHMS = SearchAlgorithms.all();

    private static final List<String> DESCRIPTIONS = List.of(
            "Expands the oldest cell first (FIFO queue), layer by layer. Always finds a shortest path.",
            "Expands the newest cell first (stack), diving deep. Finds a path, but often a long one.",
            "Expands the cell that looks closest to the exit (heuristic only). Fast, but not always shortest.",
            "Expands the lowest cost so far + heuristic. Finds a shortest path, usually with fewer cells than BFS.",
            "Depth-first with a depth limit of 0, 1, 2, ... starting over each time. Finds a shortest path.");

    private static final int TIMING_RUNS = 5;

    private final Supplier<GameEngine> engines;
    private final Runnable onChange;
    private final Consumer<List<Position>> onWalk;
    private final Runnable onCompare;

    private final ChoiceBox<String> algoBox = new ChoiceBox<>();
    private final Label description = new Label();
    private final Label guarantee = new Label();
    private final Button runButton = new Button("Run");
    private final Button stepButton = new Button("Step");
    private final Button backButton = new Button("Back");
    private final Button resetButton = new Button("Reset");
    private final Button walkButton = new Button("Walk path");
    private final Button compareButton = new Button("Compare all algorithms");
    private final Slider speed = new Slider(1, 60, 10);
    private final Label expandedValue = new Label("-");
    private final Label frontierValue = new Label("-");
    private final Label pathValue = new Label("-");
    private final Label timeValue = new Label("-");
    private final Label energyValue = new Label("-");
    private final Label status = new Label("Press Run or Step to watch the search.");
    private final VBox log = new VBox(4);
    private final Region exploredIcon = swatch();
    private final Region frontierIcon = new Region();
    private SearchNarrator narrator;
    private String narration = "";
    private Consumer<SearchResult<Position>> onFinished = r -> { };
    private boolean reported;
    private BooleanSupplier monster = () -> false;
    private String routeNote;          // set while a route planned again during a walk is shown
    private Runnable onSearch = () -> { };
    private IntConsumer onAlgorithm = i -> { };
    private Position plannedFrom;     // where the shown search started

    private SearchResult<Position> result;
    private SearchPlayback<Position> playback;
    private long bestNanos;
    private boolean running;
    private long lastNanos;
    private double carry;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastNanos == 0) {
                lastNanos = now;
                return;
            }
            carry += (now - lastNanos) / 1_000_000_000.0 * speed.getValue() * (playback == null ? 1 : playback.pace());
            lastNanos = now;
            boolean moved = false;
            while (carry >= 1 && playback != null && !playback.isFinished()) {
                playback.step();
                carry -= 1;
                moved = true;
            }
            if (playback == null || playback.isFinished()) {
                pause();
            }
            if (moved) {
                refresh();
            }
        }
    };

    /**
     * @param engines   supplies the CURRENT game (it changes when another level is chosen)
     * @param onCompare opens the comparison window for the current position
     */
    public AiPanel(Supplier<GameEngine> engines, Runnable onChange, Consumer<List<Position>> onWalk,
                   Runnable onCompare) {
        this.engines = engines;
        this.onChange = onChange;
        this.onWalk = onWalk;
        this.onCompare = onCompare;

        getStyleClass().add("ai-panel");
        setPrefWidth(270);
        setMinWidth(270);

        Label heading = new Label("AI panel");
        heading.getStyleClass().add("ai-heading");

        for (SearchAlgorithm a : ALGORITHMS) {
            algoBox.getItems().add(a.name());
        }
        algoBox.getSelectionModel().select(0);
        algoBox.setMaxWidth(Double.MAX_VALUE);
        algoBox.getSelectionModel().selectedIndexProperty().addListener((o, a, b) -> {
            invalidate();
            onAlgorithm.accept(b.intValue());
        });

        description.getStyleClass().add("ai-muted");
        description.setWrapText(true);
        description.setMinHeight(52);
        guarantee.getStyleClass().add("ai-text");

        HBox controls = new HBox(6, runButton, backButton, stepButton, resetButton);
        speed.setBlockIncrement(1);
        Label speedLabel = new Label("Speed (cells/s)");
        speedLabel.getStyleClass().add("ai-muted");

        runButton.setOnAction(e -> toggleRun());
        stepButton.setOnAction(e -> {
            pause();
            ensurePlayback();
            if (!playback.isFinished()) {
                beginViewing();
            }
            playback.step();
            refresh();
        });
        backButton.setOnAction(e -> {
            pause();
            ensurePlayback();
            playback.stepBack();
            refresh();
        });
        resetButton.setOnAction(e -> {
            pause();
            if (playback != null) {
                playback.reset();
            }
            refresh();
        });
        walkButton.setOnAction(e -> {
            if (result != null && result.found()) {
                onWalk.accept(result.path());
            }
        });
        walkButton.setMaxWidth(Double.MAX_VALUE);
        compareButton.setMaxWidth(Double.MAX_VALUE);
        compareButton.setOnAction(e -> {
            pause();
            onCompare.run();
        });

        GridPane metrics = new GridPane();
        metrics.setHgap(10);
        metrics.setVgap(4);
        ColumnConstraints names = new ColumnConstraints();
        names.setMinWidth(105);
        ColumnConstraints values = new ColumnConstraints();
        values.setHgrow(Priority.ALWAYS);
        values.setMaxWidth(145);
        metrics.getColumnConstraints().addAll(names, values);
        addMetric(metrics, 0, "Cells expanded", expandedValue);
        addMetric(metrics, 1, "Frontier size", frontierValue);
        addMetric(metrics, 2, "Path length", pathValue);
        addMetric(metrics, 3, "Search time", timeValue);
        addMetric(metrics, 4, "Energy check", energyValue);
        status.getStyleClass().add("ai-status");
        status.setWrapText(true);

        frontierIcon.setMinSize(14, 14);
        frontierIcon.setPrefSize(14, 14);
        getChildren().addAll(heading, algoBox, description, guarantee, controls, speedLabel, speed,
                walkButton, metrics, status, legend(), compareButton, logBox());
        for (var n : new javafx.scene.Node[] {algoBox, runButton, stepButton, backButton, resetButton, walkButton,
                compareButton, speed}) {
            n.setFocusTraversable(false); // keep keyboard focus on the game so arrows/WASD keep working
        }
        invalidate();
    }

    /** Chooses algorithm 0..3 and starts replaying its search from the player's cell. */
    public void runAlgorithm(int index) {
        invalidate();
        algoBox.getSelectionModel().select(index);
        toggleRun();
    }

    /**
     * Shows a route that was planned again during a walk: its finished picture at once, without replaying it
     * and without telling the listener.
     */
    public void showReplanned(SafePlanner.Plan plan, String message) {
        pause();
        result = plan.result();
        playback = new SearchPlayback<>(result);
        while (!playback.isFinished()) {
            playback.step();
        }
        narrator = null;                   // the walk is not narrated cell by cell again
        routeNote = plan.avoidedEnemy() ? " This route keeps clear of the monster." : " This route crosses the danger zone.";
        reported = true;
        narration = message;
        addToLog(result.found() ? message + " New route: " + result.pathLength() + " moves, " + result.explored().size()
                + " cells expanded." : message);
        refresh();
    }

    /** Tells the panel whether a monster is on the island, so the preview can say it ignores it. */
    public void setMonster(BooleanSupplier monster) {
        this.monster = monster;
        refresh();
    }

    /** Called whenever the viewer starts watching a search, by any button of this panel or by {@link #runAlgorithm}. */
    public void setOnSearch(Runnable onSearch) {
        this.onSearch = onSearch;
    }

    /** Called with the new index whenever the selected algorithm changes. */
    public void setOnAlgorithmPicked(IntConsumer onAlgorithm) {
        this.onAlgorithm = onAlgorithm;
    }

    /** The AI Agent walks by itself, so it gets no "Walk path" button. */
    public void setAutoWalk(boolean autoWalk) {
        walkButton.setVisible(!autoWalk);
        walkButton.setManaged(!autoWalk);
    }

    private void beginViewing() {
        reported = false;
        onSearch.run();
    }

    /** Continues a replay that {@link #pause} interrupted. */
    public void resume() {
        if (playback != null && !playback.isFinished() && !running) {
            toggleRun();
        }
    }

    /** Called once each time a replay reaches its end. */
    public void setListener(Consumer<SearchResult<Position>> onFinished) {
        this.onFinished = onFinished;
    }

    /** What the search is doing right now, in words; empty when nothing is being replayed. */
    public String narration() {
        return narration;
    }

    public int algorithm() {
        return algoBox.getSelectionModel().getSelectedIndex();
    }

    /** True while the search replay is running automatically. */
    public boolean isRunning() {
        return running;
    }

    /** Current replay state for the renderer, or null if nothing has been run yet. */
    public PlaybackSnapshot<Position> snapshot() {
        return playback == null ? null : playback.snapshot();
    }

    /** Throws away the current plan (algorithm changed, player moved, game reset). */
    public void invalidate() {
        pause();
        playback = null;
        result = null;
        narrator = null;
        routeNote = null;
        narration = "";
        reported = false;
        log.getChildren().clear();
        refresh();
    }

    public void pause() {
        if (running) {
            running = false;
            timer.stop();
            lastNanos = 0;
            carry = 0;
            runButton.setText("Run");
        }
    }

    private void toggleRun() {
        if (running) {
            pause();
            return;
        }
        if (playback != null && playback.isFinished()) {
            playback = null;               // running again means searching again, from where the walker stands now
        }
        ensurePlayback();
        beginViewing();
        running = true;
        runButton.setText("Pause");
        timer.start();
        refresh();
    }

    private void ensurePlayback() {
        GameEngine engine = engines.get();
        if (playback != null && engine.player().equals(plannedFrom)) {
            return;
        }
        plannedFrom = engine.player();
        routeNote = null;
        SearchAlgorithm algo = ALGORITHMS.get(algoBox.getSelectionModel().getSelectedIndex());
        GridSearchProblem problem = new GridSearchProblem(engine.map(), engine.player(), engine.map().exit());
        result = algo.search(problem, true); // recorded run, used for the replay
        bestNanos = Long.MAX_VALUE;           // separate runs without recording, for an honest time
        for (int i = 0; i < TIMING_RUNS; i++) {
            bestNanos = Math.min(bestNanos, algo.search(problem, false).elapsedNanos());
        }
        playback = new SearchPlayback<>(result);
        narrator = new SearchNarrator(result, problem, algo.name());
        reported = false;
    }

    private void refresh() {
        int idx = algoBox.getSelectionModel().getSelectedIndex();
        SearchAlgorithm algo = ALGORITHMS.get(idx);
        description.setText(DESCRIPTIONS.get(idx));
        guarantee.setText("Shortest path guaranteed: " + (algo.guaranteesShortestPath() ? "yes" : "no"));

        if (playback == null) {
            expandedValue.setText("-");
            frontierValue.setText("-");
            pathValue.setText("-");
            timeValue.setText("-");
            energyValue.setText("-");
            status.setText("Plans from the player's cell to the exit. Press Run or Step." + ignoresMonster());
        } else {
            PlaybackSnapshot<Position> s = playback.snapshot();
            expandedValue.setText(s.expanded() + " / " + s.total());
            frontierValue.setText(String.valueOf(s.frontier().size()));
            timeValue.setText(formatNanos(bestNanos) + " (best of " + TIMING_RUNS + ", no recording)");
            if (playback.isFinished()) {
                pathValue.setText(result.found() ? result.pathLength() + " moves" : "no path");
                status.setText(result.found() ? "Goal found." : "Search finished: the exit cannot be reached.");
                energyValue.setText(result.found() ? energyCheck() : "-");
            } else {
                pathValue.setText("-");
                energyValue.setText("-");
                status.setText(s.current() == null ? "Start cell queued. Press Step."
                        : "Expanded (" + s.current().x() + ", " + s.current().y() + ")");
            }
            status.setText(status.getText() + ignoresMonster());
        }
        boolean finishedFound = playback != null && playback.isFinished() && result.found();
        walkButton.setDisable(!finishedFound);
        explain();
        onChange.run();
        if (playback != null && playback.isFinished() && !reported) {
            reported = true;
            onFinished.accept(result);
        }
    }

    private void explain() {
        javafx.scene.paint.Color wave = ColorTheme.wave(algorithm());
        exploredIcon.setStyle("-fx-background-color: " + toCss(wave.darker()) + "; -fx-border-color: " + toCss(wave) + ";");
        frontierIcon.setStyle("-fx-background-color: white; -fx-background-radius: 7; -fx-border-radius: 7; -fx-border-width: 3; -fx-border-color: " + toCss(wave) + ";");
        if (playback == null || narrator == null) {
            return;
        }
        int at = playback.isFinished() ? playback.total() + 1 : playback.position();
        int waiting = playback.snapshot().frontier().size();
        String line = running && playback.pace() > 1 ? narrator.summary(at, waiting) : narrator.narrate(at, waiting);
        if (line.equals(narration)) {
            return;
        }
        narration = line;
        addToLog(line);
    }

    private String ignoresMonster() {
        if (routeNote != null) {
            return routeNote;
        }
        return monster.getAsBoolean() ? " This preview ignores the monster." : "";
    }

    private void addToLog(String line) {
        Label entry = new Label(line);
        entry.getStyleClass().add("ai-muted");
        entry.setWrapText(true);
        entry.setMinHeight(Region.USE_PREF_SIZE);
        log.getChildren().add(0, entry);
        if (log.getChildren().size() > 8) {
            log.getChildren().remove(8);
        }
    }

    /** The newest explanation is on top; older lines run off the bottom of the panel. */
    private Region logBox() {
        javafx.scene.layout.Pane pane = new javafx.scene.layout.Pane(log);
        log.prefWidthProperty().bind(pane.widthProperty());
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(pane.widthProperty());
        clip.heightProperty().bind(pane.heightProperty());
        pane.setClip(clip);
        pane.setMinHeight(0);
        pane.setPrefHeight(0);
        VBox.setVgrow(pane, Priority.ALWAYS);
        return pane;
    }

    /**
     * Predicts, on a copy of the game, whether following the found path survives the energy rules.
     * The search itself ignores energy (it finds a path, not a survivable plan).
     */
    private String energyCheck() {
        GameEngine engine = engines.get();
        if (!result.path().get(0).equals(engine.player())) {
            return "-";
        }
        PathPreview p = engine.preview(result.path());
        return switch (p.status()) {
            case WON -> "survives, " + p.energyLeft() + " left at exit";
            case LOST -> "runs out after " + p.movesMade() + " moves";
            case PLAYING -> "-";
        };
    }

    private static String formatNanos(long nanos) {
        return nanos < 1_000_000 ? String.format("%.0f µs", nanos / 1000.0) : String.format("%.2f ms", nanos / 1_000_000.0);
    }

    private static void addMetric(GridPane grid, int row, String name, Label value) {
        Label n = new Label(name);
        n.getStyleClass().add("ai-muted");
        value.getStyleClass().add("ai-value");
        value.setWrapText(true);
        grid.add(n, 0, row);
        grid.add(value, 1, row);
    }

    private VBox legend() {
        VBox box = new VBox(4);
        box.getChildren().addAll(
                legendRow(exploredIcon, "explored"),
                legendRow(frontierIcon, "frontier (waiting)"),
                legendRow(dot(Color.TRANSPARENT, Color.web("#ff4fd8")), "current cell"),
                legendRow(dot(Color.WHITE, null), "final path"));
        return box;
    }

    private static HBox legendRow(Region icon, String text) {
        Label l = new Label(text);
        l.getStyleClass().add("ai-muted");
        HBox row = new HBox(8, icon, l);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return row;
    }

    private static Region swatch() {
        Region holder = new Region();
        holder.setMinSize(14, 14);
        holder.setPrefSize(14, 14);
        return holder;
    }

    private static Region dot(Color fill, Color ring) {
        Region holder = new Region();
        holder.setMinSize(14, 14);
        holder.setPrefSize(14, 14);
        String bg = fill.equals(Color.TRANSPARENT) ? "transparent" : toCss(fill);
        String border = ring == null ? "transparent" : toCss(ring);
        holder.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 7; -fx-border-radius: 7;"
                + " -fx-border-color: " + border + "; -fx-border-width: 2;");
        return holder;
    }

    private static String toCss(Color c) {
        return String.format("#%02x%02x%02x", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }
}
