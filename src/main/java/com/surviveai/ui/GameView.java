package com.surviveai.ui;

import com.surviveai.level.PlayableLevel;
import com.surviveai.metrics.BenchmarkRunner;
import com.surviveai.metrics.ComparisonReport;
import com.surviveai.model.Direction;
import com.surviveai.model.Position;
import com.surviveai.playback.AgentController;
import com.surviveai.playback.WalkRemark;
import com.surviveai.playback.WalkSpeed;
import com.surviveai.render.IslandRenderer;
import com.surviveai.render.MiniMap;
import com.surviveai.render.PackText;
import com.surviveai.render.RobotSprites;
import com.surviveai.render.SpriteImages;
import com.surviveai.rules.EnemyController;
import com.surviveai.rules.EnemySpawn;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameStatus;
import com.surviveai.rules.LossReason;
import com.surviveai.rules.MoveResult;
import com.surviveai.rules.PathPreview;
import com.surviveai.rules.SafePlanner;
import com.surviveai.rules.Stars;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import com.surviveai.visual.Camera;
import com.surviveai.visual.Footprint;
import com.surviveai.visual.GroundLayer;
import com.surviveai.visual.MoveAnimator;
import com.surviveai.visual.PortraitPainter;
import com.surviveai.visual.Weather;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * The game screen: the island map is the focus; a HUD card, a minimap and the collapsible AI drawer sit around it.
 * It forwards input to {@link GameEngine} (all rules live there) and only animates how the result looks.
 */
final class GameView extends BorderPane {

    private static final double WALK_FOOT = 28;

    private final Session session;
    private final Runnable onMenu;
    private final String stylesheet;

    private PlayableLevel level;
    private GameEngine engine;
    private IslandRenderer renderer;
    private MiniMap miniMap;
    private final Camera cam = new Camera();
    private MoveAnimator anim;
    private final List<Footprint> prints = new ArrayList<>();
    private Direction facing = Direction.DOWN;
    private final Deque<Direction> held = new ArrayDeque<>();
    private final Deque<Direction> walkQueue = new ArrayDeque<>();
    private int zoom = 2;
    private boolean follow = true;
    private boolean pendingResults;
    private boolean resultsShown;
    private boolean footLeft;
    private final AgentController agent;
    private final boolean robot;
    private List<Position> planned = List.of();
    private Position hint;
    private double hintUntil;
    private EnemyController enemy;     // null while the monster is switched off
    private MoveAnimator foeAnim;
    private double hitAt = -100;
    private String alert;              // a short remark that takes over the speech bubble
    private double alertUntil;
    private final long t0 = System.nanoTime();
    private final StackPane pauseOverlay = new StackPane();
    private boolean paused;
    private boolean replayWasRunning;
    private int monsterHits;
    private final List<Button> brainButtons = new ArrayList<>();   // the AI Agent's on-screen algorithm buttons
    private Region hudCard, hudControls, hudMini, hudCorner;       // the boxes floating over the map
    private boolean comparing;                                     // a comparison is being measured
    private boolean closed;                                        // this screen was left
    private final Button speedBtn = new Button();

    private final Canvas canvas = new Canvas();
    private final StackPane mapPane = new StackPane();
    private final AiPanel aiPanel;
    private final AiDrawer drawer;
    private final Canvas portrait = new Canvas(56, 60);
    private final Label nameLabel = new Label();
    private final Label statLabel = new Label();
    private final HBox segments = new HBox(2);
    private final Label biomeLabel = new Label();
    private final Canvas miniCanvas = new Canvas();
    private final StackPane resultsOverlay = new StackPane();
    private final ChoiceBox<String> levelBox = new ChoiceBox<>();
    private final Button moodBtn = new Button();
    private final Button zoomBtn = new Button();
    private final Button enemyBtn = new Button();
    private final AnimationTimer loop;
    private final Map<String, Image> faces = new HashMap<>();

    GameView(Session session, Runnable onMenu, String stylesheet) {
        this.session = session;
        this.onMenu = onMenu;
        this.stylesheet = stylesheet;
        getStyleClass().add("game-root");
        robot = session.mode == Session.Mode.AGENT;
        agent = new AgentController(robot);

        aiPanel = new AiPanel(() -> engine, () -> { }, path -> {
            agent.enter();
            startWalk(path);
        }, this::compareAlgorithms);
        aiPanel.setAutoWalk(robot);
        aiPanel.setOnSearch(this::searchStarted);
        aiPanel.setOnAlgorithmPicked(index -> {
            if (agent.brainChanged(index)) {
                takeControl();
            }
        });
        drawer = new AiDrawer(aiPanel, () -> follow = true);
        aiPanel.setMonster(() -> enemy != null);
        aiPanel.setListener(result -> {
            if (agent.state() != AgentController.State.SEARCHING) {
                return;
            }
            planned = result.path();
            agent.searchFinished(result.found());
            if (agent.state() == AgentController.State.WALKING) {
                startWalk(planned);
            }
        });

        // top-left card
        for (int i = 0; i < 12; i++) {
            Rectangle r = new Rectangle(10, 12);
            segments.getChildren().add(r);
        }
        nameLabel.getStyleClass().add("hud-name");
        statLabel.getStyleClass().add("hud-text");
        VBox info = new VBox(4, nameLabel, segments, statLabel);
        HBox card = new HBox(10, portrait, info);
        card.getStyleClass().add("hud-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMouseTransparent(true);

        // top-right controls
        for (PlayableLevelName n : PlayableLevelName.of(session)) {
            levelBox.getItems().add(n.name());
        }
        levelBox.getSelectionModel().select(session.level);
        levelBox.getSelectionModel().selectedIndexProperty().addListener((o, a, b) -> {
            if (b.intValue() >= 0 && b.intValue() != session.level) {
                session.level = b.intValue();
                loadLevel();
            }
        });
        levelBox.setFocusTraversable(false);
        moodBtn.setFocusTraversable(false);
        zoomBtn.setFocusTraversable(false);
        enemyBtn.setFocusTraversable(false);
        enemyBtn.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            session.toggleEnemy();
            loadLevel();               // the monster joins or leaves a fresh game
        });
        moodBtn.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            cycleMood();
        });
        zoomBtn.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            cycleZoom();
        });
        Button menuBtn = new Button("MENU");
        menuBtn.setFocusTraversable(false);
        menuBtn.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            if (resultsOverlay.isVisible()) {
                leave();
            } else {
                pause();
            }
        });
        biomeLabel.getStyleClass().add("hud-text");
        HBox controls = new HBox(8, biomeLabel, levelBox, enemyBtn, moodBtn, zoomBtn, menuBtn);
        controls.setAlignment(Pos.CENTER_RIGHT);
        controls.getStyleClass().add("hud-card");

        // minimap
        StackPane mini = new StackPane(miniCanvas);
        mini.getStyleClass().add("hud-card");
        mini.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        mini.setOnMouseClicked(e -> {
            double[] w = MiniMap.toWorld(e.getX() - mini.getPadding().getLeft(), e.getY() - mini.getPadding().getTop());
            cam.centerOn(w[0], w[1]);
            follow = false;
        });
        Label keys = new Label(robot
                ? "TAB: PANEL  Z: ZOOM  M: LIGHT  H: HINT\nR: RESET  C: CENTER  N: SOUND  ESC: PAUSE"
                : "1 BFS   2 DFS   3 GREEDY   4 A*   5 IDS   H: HINT   ENTER: WALK THE PATH"
                        + "\nARROWS/WASD: MOVE  TAB: PANEL  Z: ZOOM  M: LIGHT  R: RESET  C: CENTER  N: SOUND  ESC: PAUSE");
        keys.getStyleClass().add("hud-hint");
        keys.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
        keys.setMouseTransparent(true);

        buildResultsOverlay();
        pauseOverlay.getStyleClass().add("results-overlay");
        pauseOverlay.setVisible(false);
        Region corner = robot ? new VBox(8, brainBar(), keys) : keys;
        if (corner instanceof VBox box) {
            box.setAlignment(Pos.BOTTOM_RIGHT);
            box.setPickOnBounds(false);
        }
        for (Region r : new Region[] {card, controls, keys, corner}) {
            r.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        }
        mapPane.setMinSize(0, 0);
        mapPane.getChildren().addAll(canvas, card, controls, mini, corner, resultsOverlay, pauseOverlay);
        StackPane.setAlignment(card, Pos.TOP_LEFT);
        StackPane.setAlignment(controls, Pos.TOP_RIGHT);
        StackPane.setAlignment(mini, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(corner, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(card, new Insets(10));
        StackPane.setMargin(controls, new Insets(10));
        StackPane.setMargin(mini, new Insets(10));
        StackPane.setMargin(corner, new Insets(10));
        hudCard = card;
        hudControls = controls;
        hudMini = mini;
        hudCorner = corner;
        canvas.widthProperty().bind(mapPane.widthProperty());
        canvas.heightProperty().bind(mapPane.heightProperty());
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(mapPane.widthProperty());
        clip.heightProperty().bind(mapPane.heightProperty());
        mapPane.setClip(clip);
        setCenter(mapPane);
        setRight(drawer);
        HBox.setHgrow(mapPane, Priority.ALWAYS);

        loadLevel();
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick((now - t0) / 1e9);
            }
        };
        loop.start();
    }

    /** Names for the level selector. */
    private record PlayableLevelName(String name) {
        static List<PlayableLevelName> of(Session s) {
            List<PlayableLevelName> l = new ArrayList<>();
            for (PlayableLevel p : s.levels) {
                l.add(new PlayableLevelName(p.name()));
            }
            return l;
        }
    }

    private double now() {
        return (System.nanoTime() - t0) / 1e9;
    }

    private static double cellX(Position p) {
        return p.x() * GroundLayer.TILE + 16;
    }

    private static double cellY(Position p) {
        return p.y() * GroundLayer.TILE + WALK_FOOT;
    }

    /** AI Agent mode: pick its brain with one click; the robot then searches and walks on its own. */
    private HBox brainBar() {
        HBox bar = new HBox(8);
        var algorithms = SearchAlgorithms.all();
        for (int i = 0; i < algorithms.size(); i++) {
            int index = i;
            Button b = new Button((i + 1) + "  " + algorithms.get(i).name().toUpperCase());
            b.getStyleClass().add("brain-btn");
            b.setFocusTraversable(false);
            b.setOnAction(e -> choose(index));
            brainButtons.add(b);
            bar.getChildren().add(b);
        }
        speedBtn.setFocusTraversable(false);
        speedBtn.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            session.walkSpeed = session.walkSpeed.next();
            refreshButtons();
        });
        bar.getChildren().add(speedBtn);
        bar.getStyleClass().add("hud-card");
        bar.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return bar;
    }

    // ---------------------------------------------------------------- pause
    private void pause() {
        if (paused) {
            return;
        }
        paused = true;
        held.clear();
        replayWasRunning = aiPanel.isRunning();
        aiPanel.pause();
        drawer.setDisable(true);
        showPauseCard();
        pauseOverlay.setVisible(true);
    }

    private void showPauseCard() {
        Canvas title = PackText.headline("PAUSED", 28, Color.rgb(242, 193, 78));
        VBox box = new VBox(12, title,
                pauseButton("RESUME", this::resume),
                pauseButton("RESTART LEVEL", this::reset),
                pauseButton("HOW TO PLAY", () -> pauseOverlay.getChildren().setAll(HowToPlay.card(this::showPauseCard))),
                pauseButton("MAIN MENU", this::leave));
        if (Sounds.hasVoices()) {
            Button voices = pauseButton("VOICES: " + (session.sounds.voicesOn() ? "ON" : "OFF"), () -> {
                session.sounds.toggleVoices();
                showPauseCard();
            });
            box.getChildren().add(box.getChildren().size() - 1, voices);   // above MAIN MENU
        }
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("results-card");
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        pauseOverlay.getChildren().setAll(box);
    }

    private Button pauseButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setMinWidth(220);
        b.setFocusTraversable(false);
        b.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            action.run();
        });
        return b;
    }

    private void closePause() {
        paused = false;
        pauseOverlay.setVisible(false);
        drawer.setDisable(false);
    }

    private void resume() {
        closePause();
        if (replayWasRunning) {
            aiPanel.resume();
        }
    }

    // ---------------------------------------------------------------- level and state
    private void loadLevel() {
        closePause();
        level = session.levels.get(session.level);
        engine = level.newEngine();
        enemy = session.enemyOn()
                ? EnemySpawn.choose(level.map()).map(cell -> new EnemyController(engine, cell)).orElse(null)
                : null;
        calmMonster();
        renderer = new IslandRenderer(level.map(), level.terrain());
        renderer.setWeather(Weather.forLevel(session.level));
        session.sounds.ambient(Weather.forLevel(session.level) == Weather.RAIN);
        miniMap = new MiniMap(level.map(), level.terrain());
        miniCanvas.setWidth(miniMap.width());
        miniCanvas.setHeight(miniMap.height());
        cam.setWorld(renderer.worldWidth(), renderer.worldHeight());
        cam.setMargin(110);
        anim = new MoveAnimator(cellX(engine.player()), cellY(engine.player()));
        facing = Direction.DOWN;
        prints.clear();
        held.clear();
        walkQueue.clear();
        resultsOverlay.setVisible(false);
        pendingResults = false;
        resultsShown = false;
        takeControl();
        follow = true;
        cam.centerOn(cellX(engine.player()), cellY(engine.player()));
        refreshButtons();
    }

    private void reset() {
        closePause();
        engine.reset();
        renderer.foodEaten(null, 0);
        if (enemy != null) {
            enemy.reset();
        }
        calmMonster();
        anim.teleport(cellX(engine.player()), cellY(engine.player()));
        facing = Direction.DOWN;
        prints.clear();
        held.clear();
        walkQueue.clear();
        resultsOverlay.setVisible(false);
        pendingResults = false;
        resultsShown = false;
        takeControl();
        follow = true;
    }

    private void calmMonster() {
        foeAnim = enemy == null ? null : new MoveAnimator(cellX(enemy.position()), cellY(enemy.position()));
        hitAt = -100;
        monsterHits = 0;
        alert = null;
    }

    void stop() {
        closed = true;
        loop.stop();
        aiPanel.pause();
    }

    private void leave() {
        stop();
        onMenu.run();
    }

    private void refreshButtons() {
        moodBtn.setText("LIGHT: " + session.mood.name());
        zoomBtn.setText("ZOOM x" + zoom);
        enemyBtn.setText("ENEMY: " + (session.enemyOn() ? "ON" : "OFF"));
        enemyBtn.setDisable(!session.enemyAvailable());
        speedBtn.setText("SPEED: " + session.walkSpeed.name());
    }

    private void cycleMood() {
        session.mood = session.mood.next();
        refreshButtons();
    }

    private void cycleZoom() {
        zoom = zoom == 3 ? 2 : zoom == 2 ? 1 : 3;
        refreshButtons();
    }

    // ---------------------------------------------------------------- input
    void onKey(KeyEvent e) {
        KeyCode k = e.getCode();
        if (paused) {
            if (k == KeyCode.ESCAPE) {
                resume();
            } else if (k == KeyCode.N) {
                session.sounds.toggleMute();
            } else if (k == KeyCode.V && Sounds.hasVoices()) {
                session.sounds.toggleVoices();
                showPauseCard();
            }
            e.consume();
            return;
        }
        Direction d = direction(k);
        if (d != null && !agent.acceptsMoveKeys()) {
            if (engine.status() == GameStatus.PLAYING) {
                say("I walk by myself. Pick my brain: 1, 2, 3, 4 or 5.", now());
            }
        } else if (d != null) {
            if (!held.contains(d)) {
                held.addLast(d);
            }
            walkQueue.clear();
            if (agent.state() != AgentController.State.IDLE) {
                takeControl();
            }
        } else if (algorithmKey(k) >= 0) {
            choose(algorithmKey(k));
        } else if (k == KeyCode.ENTER) {
            if (engine.status() == GameStatus.PLAYING && agent.enter()) {
                startWalk(planned);
            }
        } else if (k == KeyCode.N) {
            say(session.sounds.toggleMute() ? "Sound off." : "Sound on.", now());
        } else if (k == KeyCode.V && Sounds.hasVoices()) {
            say(session.sounds.toggleVoices() ? "Voices on." : "Voices off.", now());
        } else if (k == KeyCode.H) {
            showHint();
        } else if (k == KeyCode.R) {
            reset();
        } else if (k == KeyCode.TAB) {
            drawer.toggle();
        } else if (k == KeyCode.Z) {
            cycleZoom();
        } else if (k == KeyCode.M) {
            cycleMood();
        } else if (k == KeyCode.C) {
            follow = true;
        } else if (k == KeyCode.ESCAPE) {
            if (resultsOverlay.isVisible()) {
                leave();
            } else {
                pause();
            }
        } else {
            return;
        }
        e.consume();
    }

    void onKeyReleased(KeyEvent e) {
        Direction d = direction(e.getCode());
        if (d != null) {
            held.remove(d);
        }
    }

    void releaseAllKeys() {
        held.clear();
    }

    private static int algorithmKey(KeyCode k) {
        return switch (k) {
            case DIGIT1, NUMPAD1 -> 0;
            case DIGIT2, NUMPAD2 -> 1;
            case DIGIT3, NUMPAD3 -> 2;
            case DIGIT4, NUMPAD4 -> 3;
            case DIGIT5, NUMPAD5 -> 4;
            default -> -1;
        };
    }

    private void choose(int index) {
        if (!agent.choose(index, engine.status() != GameStatus.PLAYING)) {
            return;
        }
        walkQueue.clear();
        held.clear();
        hint = null;
        planned = List.of();
        if (!drawer.isOpen()) {
            drawer.toggle();
        }
        follow = true;
        session.sounds.play(Sounds.Cue.SEARCH);
        aiPanel.runAlgorithm(index);
    }

    /** The AI panel started showing a search that no algorithm key asked for (its Run or Step button). */
    private void searchStarted() {
        if (agent.state() == AgentController.State.SEARCHING
                || !agent.choose(aiPanel.algorithm(), engine.status() != GameStatus.PLAYING)) {
            return;
        }
        walkQueue.clear();
        held.clear();
        hint = null;
        planned = List.of();
        follow = true;
    }

    /** Marks only the next cell of the chosen algorithm's path (A* if none was chosen yet). */
    private void showHint() {
        if (engine.status() != GameStatus.PLAYING) {
            return;
        }
        SearchAlgorithm algo = SearchAlgorithms.all().get(agent.algorithm() >= 0 ? agent.algorithm() : 3);
        var result = SafePlanner.plan(engine.map(), engine.player(), engine.map().exit(), monsterCell(), algo, false).result();
        hint = result.found() && result.path().size() > 1 ? result.path().get(1) : null;
        hintUntil = now() + 2.5;
    }

    /** Cancels any search or autonomous walk and forgets its drawing. */
    private void takeControl() {
        agent.cancel();
        walkQueue.clear();
        planned = List.of();
        hint = null;
        alert = null;
        aiPanel.invalidate();
    }

    private static Direction direction(KeyCode k) {
        return switch (k) {
            case UP, W -> Direction.UP;
            case RIGHT, D -> Direction.RIGHT;
            case DOWN, S -> Direction.DOWN;
            case LEFT, A -> Direction.LEFT;
            default -> null;
        };
    }

    /** Autonomous mode: the character follows the path found by the selected algorithm, step by step. */
    private void startWalk(List<Position> path) {
        walkQueue.clear();
        held.clear();
        if (path.isEmpty() || !path.get(0).equals(engine.player())) {
            agent.cancel();
            return;
        }
        follow = true;
        if (enemy == null) {
            queue(path);
        } else {
            replan(false, false, now());
        }
    }

    private void queue(List<Position> path) {
        walkQueue.clear();
        for (int i = 1; i < path.size(); i++) {
            Direction d = Direction.between(path.get(i - 1), path.get(i));
            if (d == null) {
                break;
            }
            walkQueue.addLast(d);
        }
    }

    /** Searches again from where the walker stands, keeping away from the monster when a route allows it. */
    private void replan(boolean monsterMoved, boolean hit, double t) {
        var plan = SafePlanner.plan(engine.map(), engine.player(), engine.map().exit(), enemy.position(),
                SearchAlgorithms.all().get(aiPanel.algorithm()), true);
        String message = WalkRemark.of(plan.avoidedEnemy(), monsterMoved, hit);
        aiPanel.showReplanned(plan, message);
        say(message, t);
        queue(plan.result().path());
    }

    private void say(String message, double t) {
        alert = message;
        alertUntil = t + 2.2;
    }

    private Position monsterCell() {
        return enemy == null ? null : enemy.position();
    }

    private void step(Direction d, boolean automatic, double t) {
        Position before = engine.player();
        int food = engine.foodEaten();
        MoveResult r = engine.tryMove(d);
        facing = d;
        if (r != MoveResult.MOVED) {
            walkQueue.clear();
            if (automatic) {
                agent.cancel();
            }
            return;
        }
        hint = null;
        Position after = engine.player();
        anim.setDuration(automatic && robot ? session.walkSpeed.secondsPerStep() : MoveAnimator.DURATION);
        anim.moveTo(cellX(after), cellY(after), t);
        if (engine.foodEaten() > food) {
            renderer.foodEaten(after, t);
            session.sounds.play(Sounds.Cue.FOOD);
        } else {
            session.sounds.play(Sounds.Cue.STEP);
        }
        footLeft = !footLeft;
        prints.add(new Footprint(cellX(before) + (footLeft ? -3 : 3), cellY(before) - 1, t, footLeft));
        if (prints.size() > 40) {
            prints.remove(0);
        }
        if (!automatic) {
            aiPanel.invalidate();
        }
        var event = enemy == null ? EnemyController.Event.NONE : enemy.afterPlayerMove();
        boolean stirred = event == EnemyController.Event.MOVED || event == EnemyController.Event.HIT;
        if (stirred) {
            foeAnim.moveTo(cellX(enemy.position()), cellY(enemy.position()), t);
        }
        if (event == EnemyController.Event.HIT) {
            hitAt = t;
            monsterHits++;
            session.sounds.play(Sounds.Cue.HIT);
            if (!robot) {
                session.sounds.voice(session.spec().id());
            }
            if (!automatic) {
                say("The monster hit you! -" + EnemyController.DAMAGE + " energy.", t);
            }
        }
        if (engine.status() != GameStatus.PLAYING) {
            pendingResults = true;
            held.clear();
            walkQueue.clear();
            agent.cancel();
        } else if (automatic && stirred) {
            replan(true, event == EnemyController.Event.HIT, t);
        }
    }

    // ---------------------------------------------------------------- frame
    private void tick(double t) {
        int w = (int) canvas.getWidth(), h = (int) canvas.getHeight();
        if (w < 40 || h < 40) {
            return;
        }
        if (!paused && engine.status() == GameStatus.PLAYING && anim.readyForNext(t)) {
            if (!walkQueue.isEmpty()) {
                step(walkQueue.pollFirst(), true, t);
            } else if (!held.isEmpty()) {
                step(held.peekLast(), false, t);
            }
        }
        boolean moving = anim.moving(t);
        if (agent.state() == AgentController.State.WALKING && walkQueue.isEmpty() && !moving) {
            agent.arrived();
        }
        if (hint != null && t > hintUntil) {
            hint = null;
        }
        if (alert != null && t > alertUntil) {
            alert = null;
        }
        if (!paused && pendingResults && !moving && !resultsShown) {
            showResults();
        }
        double hx = anim.x(t), hy = anim.y(t);
        cam.setView(Math.max(1, w / zoom), Math.max(1, h / zoom));
        var overlay = drawer.isOpen() ? aiPanel.snapshot() : null;
        if (follow) {
            double fx = hx, fy = hy - 14;
            if (overlay != null && overlay.current() != null && aiPanel.isRunning()) {
                fx = cellX(overlay.current());     // while a search runs, watch the cell it is exploring
                fy = cellY(overlay.current()) - 14;
            }
            cam.follow(fx, fy, moving ? .14 : .08);
        }
        boolean blink = (t % 3.4) < .12;
        int frame = moving ? anim.walkFrame(t) : ((int) Math.floor(t / .6) & 1);
        GraphicsContext g = canvas.getGraphicsContext2D();
        renderer.render(g, cam, zoom, new IslandRenderer.FrameState(t, session.mood, hx, hy, facing, moving, frame, blink,
                session.spec(), session.outfit, overlay, engine.consumedFood(), prints,
                robot ? IslandRenderer.Actor.ROBOT : IslandRenderer.Actor.HERO, speech(), hint,
                overlay == null ? -1 : aiPanel.algorithm(), monster(t)));
        miniMap.draw(miniCanvas.getGraphicsContext2D(), cam, hx, hy, engine.consumedFood(), monsterCell());
        updateHud();
        arrangeHud();
    }

    /** On a narrow window the boxes would cover each other: the right-hand one then moves below or above its neighbour. */
    private void arrangeHud() {
        double width = mapPane.getWidth();
        boolean tightTop = hudCard.getWidth() + hudControls.getWidth() + 30 > width;
        boolean tightBottom = hudMini.getWidth() + hudCorner.getWidth() + 30 > width;
        margin(hudControls, tightTop ? hudCard.getHeight() + 18 : 10, 10);
        margin(hudCorner, 10, tightBottom ? hudMini.getHeight() + 18 : 10);
    }

    private static void margin(Region box, double top, double bottom) {
        Insets now = StackPane.getMargin(box);
        if (now.getTop() != top || now.getBottom() != bottom) {
            StackPane.setMargin(box, new Insets(top, 10, bottom, 10));
        }
    }

    private IslandRenderer.Foe monster(double t) {
        if (enemy == null) {
            return null;
        }
        return new IslandRenderer.Foe(foeAnim.x(t), foeAnim.y(t), SafePlanner.dangerZone(engine.map(), enemy.position()),
                foeAnim.moving(t), (int) Math.floor(t * 12), enemy.stunTurns() > 0, t - hitAt);
    }

    /** The line in the speech bubble, or null to stay quiet. */
    private String speech() {
        if (engine.status() != GameStatus.PLAYING) {
            return null;
        }
        if (alert != null) {
            return alert;
        }
        String line = drawer.isOpen() ? aiPanel.narration() : "";
        if (line.isEmpty()) {
            return robot && engine.moves() == 0 ? "I am the AI Agent. Pick my brain: 1 BFS, 2 DFS, 3 Greedy, 4 A*, 5 IDS." : null;
        }
        if (agent.state() != AgentController.State.READY) {
            return line;
        }
        return line + " Press Enter to walk it." + (enemy == null ? "" : " (This preview ignores the monster.)");
    }

    private void updateHud() {
        for (int i = 0; i < brainButtons.size(); i++) {
            brainButtons.get(i).pseudoClassStateChanged(PseudoClass.getPseudoClass("chosen"), i == agent.algorithm());
        }
        nameLabel.setText(robot ? "AI AGENT" : session.spec().name().toUpperCase());
        int lit = (int) Math.round(12.0 * Math.max(0, engine.energy()) / engine.maxEnergy());
        Color on = lit > 6 ? Color.rgb(123, 210, 90) : lit > 3 ? Color.rgb(232, 197, 58) : Color.rgb(233, 96, 74);
        for (int i = 0; i < segments.getChildren().size(); i++) {
            ((Rectangle) segments.getChildren().get(i)).setFill(i < lit ? on : Color.rgb(58, 63, 74));
        }
        statLabel.setText("ENERGY " + Math.max(0, engine.energy()) + "/" + engine.maxEnergy() + "   FOOD " + engine.foodEaten() + "   MOVES " + engine.moves());
        Position p = engine.player();
        biomeLabel.setText(level.terrain().ground(p.x(), p.y()).name());
        String faceKey = session.spec().id() + ":" + session.outfit;
        Image face = face();
        GraphicsContext pg = portrait.getGraphicsContext2D();
        pg.setImageSmoothing(false);
        pg.setFill(Color.rgb(47, 80, 96));
        pg.fillRect(0, 0, 56, 60);
        if (robot) {
            pg.drawImage(face, 0, 0, 32, 32, 4, 6, 48, 48);
        } else {
            pg.drawImage(face, 16, 4, 56, 60, 0, 0, 56, 60);
        }
    }

    private Image face() {
        return faces.computeIfAbsent(robot ? "robot" : session.spec().id() + ":" + session.outfit,
                k -> SpriteImages.of(robot ? RobotSprites.frame(Direction.DOWN, false, 0) : PortraitPainter.paint(session.spec(), session.outfit)));
    }

    // ---------------------------------------------------------------- results and comparison
    private void buildResultsOverlay() {
        resultsOverlay.getStyleClass().add("results-overlay");
        resultsOverlay.setVisible(false);
    }

    private void showResults() {
        resultsShown = true;
        boolean won = engine.status() == GameStatus.WON;
        session.sounds.play(won ? Sounds.Cue.WIN : Sounds.Cue.LOSE);
        Canvas title = PackText.headline(won ? (robot ? "THE AGENT ESCAPED!" : level.terrain().hasDock() ? "YOU REACHED THE BOAT!" : "YOU REACHED THE EXIT!") : "OUT OF ENERGY",
                28, won ? Color.rgb(123, 210, 90) : Color.rgb(255, 138, 122));
        int shortest = session.shortestMoves();
        Canvas hero = new Canvas(PortraitPainter.W * 2, PortraitPainter.H * 2);
        hero.getGraphicsContext2D().setImageSmoothing(false);
        if (robot) {
            hero.getGraphicsContext2D().drawImage(face(), 24, 24, 128, 128);
        } else {
            hero.getGraphicsContext2D().drawImage(face(), 0, 0, hero.getWidth(), hero.getHeight());
        }
        Canvas stars = starRow(Stars.of(engine.status(), engine.moves(), shortest));
        Label sub = new Label(won ? "The island is behind you." : LossReason.of(engine.moves(), shortest, monsterHits, enemy != null));
        sub.getStyleClass().add("hud-text");
        sub.setWrapText(true);
        sub.setMaxWidth(520);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        HBox stats = new HBox(14, stat("MOVES", String.valueOf(engine.moves())), stat("SHORTEST", String.valueOf(shortest)), stat("ENERGY LEFT", String.valueOf(Math.max(0, engine.energy()))),
                stat("FOOD EATEN", String.valueOf(engine.foodEaten())));
        stats.setAlignment(Pos.CENTER);
        Button again = new Button("PLAY AGAIN");
        again.setOnAction(e -> reset());
        Button compare = new Button("COMPARE ALGORITHMS");
        compare.setOnAction(e -> compareAlgorithms());
        Button next = new Button("NEXT LEVEL");
        next.setDisable(!won || session.level + 1 >= session.levels.size());
        next.setOnAction(e -> levelBox.getSelectionModel().select(session.level + 1));  // the listener loads it
        Button menu = new Button("MENU");
        menu.setOnAction(e -> leave());
        HBox buttons = new HBox(10, again, compare, next, menu);
        buttons.setAlignment(Pos.CENTER);
        HBox top = new HBox(18, hero, stars);
        top.setAlignment(Pos.CENTER);
        VBox box = new VBox(14, title, top, sub, stats, buttons);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("results-card");
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        for (var n : new javafx.scene.Node[] {again, compare, next, menu}) {
            n.setFocusTraversable(false);
        }
        resultsOverlay.getChildren().setAll(box);
        resultsOverlay.setVisible(true);
    }

    private static Canvas starRow(int lit) {
        Canvas c = new Canvas(228, 84);
        GraphicsContext g = c.getGraphicsContext2D();
        for (int i = 0; i < 3; i++) {
            double cx = 38 + i * 76, cy = i == 1 ? 34 : 46, r = i == 1 ? 33 : 28;
            double[] xs = new double[10], ys = new double[10];
            for (int p = 0; p < 10; p++) {
                double angle = -Math.PI / 2 + p * Math.PI / 5, rr = p % 2 == 0 ? r : r * .46;
                xs[p] = cx + rr * Math.cos(angle);
                ys[p] = cy + rr * Math.sin(angle);
            }
            g.setFill(i < lit ? Color.rgb(255, 204, 58) : Color.rgb(52, 58, 73));
            g.fillPolygon(xs, ys, 10);
            g.setStroke(i < lit ? Color.rgb(122, 74, 12) : Color.rgb(12, 14, 20));
            g.setLineWidth(3);
            g.strokePolygon(xs, ys, 10);
        }
        return c;
    }

    private static VBox stat(String label, String value) {
        Label l = new Label(label);
        l.getStyleClass().add("hud-text");
        Label v = new Label(value);
        v.getStyleClass().add("results-value");
        VBox b = new VBox(6, l, v);
        b.setAlignment(Pos.CENTER);
        b.getStyleClass().add("stat-card");
        return b;
    }

    /** Where a comparison starts: the running game, or a fresh one once the player already reached an end. */
    static GameEngine comparisonStart(PlayableLevel level, GameEngine game) {
        return game.status() == GameStatus.PLAYING ? game : level.newEngine();
    }

    /** Results screen: all the algorithms on the same problem, from that start to the exit, without the monster. */
    private void compareAlgorithms() {
        if (comparing) {
            return;
        }
        comparing = true;
        say("Measuring all the algorithms...", now());
        GameEngine from = comparisonStart(level, engine).copy();   // the game may go on while we measure
        String levelName = level.name();
        // Iterative deepening makes this take a second or more, so it is measured beside the game, not in its way.
        Thread worker = new Thread(() -> measure(levelName, from), "compare");
        worker.setDaemon(true);
        worker.start();
    }

    private void measure(String levelName, GameEngine from) {
        var map = from.map();
        GridSearchProblem problem = new GridSearchProblem(map, from.player(), map.exit());
        ComparisonReport report = new BenchmarkRunner().run(problem, SearchAlgorithms.all());
        Map<String, String> checks = new HashMap<>();
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            SearchResult<Position> r = algo.search(problem);
            if (!r.found()) {
                checks.put(algo.name(), "no path");
                continue;
            }
            PathPreview p = from.preview(r.path());
            checks.put(algo.name(), switch (p.status()) {
                case WON -> "survives, " + p.energyLeft() + " energy left";
                case LOST -> "runs out after " + p.movesMade() + " moves";
                case PLAYING -> "-";
            });
        }
        Position s = from.player(), e = map.exit();
        String title = levelName + ": from (" + s.x() + ", " + s.y() + ") to (" + e.x() + ", " + e.y() + ")   energy "
                + from.energy() + " / " + from.maxEnergy();
        Platform.runLater(() -> {
            comparing = false;
            if (!closed) {
                ResultsWindow.show(title, report, checks, stylesheet);
            }
        });
    }
}
