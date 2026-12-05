package com.surviveai.ui;

import com.surviveai.character.CharacterSpec;
import com.surviveai.model.Direction;
import com.surviveai.render.IslandRenderer;
import com.surviveai.render.PackText;
import com.surviveai.render.RobotSprites;
import com.surviveai.render.SpriteImages;
import com.surviveai.visual.Camera;
import com.surviveai.visual.CharacterPainter;
import com.surviveai.visual.Mood;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Main menu: the island slowly panning behind the title, a short introduction and one big card for each mode. */
final class MainMenuView extends StackPane {

    private static final String ABOUT = "SURVIVE: AI is a university project that turns search algorithms into a survival game. "
            + "Cross the island before your energy runs out, or let the AI Agent do it, and watch BFS, DFS, "
            + "Greedy Best-First, A* and IDS think cell by cell. Then compare them: cells explored, path length and time.";

    private final Session session;
    private final IslandRenderer renderer;
    private final Camera cam = new Camera();
    private final Canvas background = new Canvas();
    private final Canvas team = new Canvas(300, 136);
    private final Canvas robot = new Canvas(300, 136);
    private final Map<String, Image> images = new HashMap<>();
    private final AnimationTimer loop;
    private final Canvas title;
    private final List<Button> cards = new ArrayList<>();
    private final StackPane howOverlay = new StackPane();
    private int selected;
    private final long t0 = System.nanoTime();

    MainMenuView(Session session, Runnable onStart, Runnable onQuick, Runnable onQuit) {
        this.session = session;
        var island = session.levels.get(session.levels.size() - 1);
        renderer = new IslandRenderer(island.map(), island.terrain());
        cam.setWorld(renderer.worldWidth(), renderer.worldHeight());
        getStyleClass().add("menu-root");

        Region shade = new Region();
        shade.getStyleClass().add("menu-center-shade");
        shade.setMouseTransparent(true);
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());

        title = PackText.headline("SURVIVE: AI", 54, Color.rgb(242, 193, 78));
        Label sub = new Label("FIND THE WAY OFF THE ISLAND. WATCH THE ALGORITHMS THINK.");
        sub.getStyleClass().add("menu-sub");
        Label about = new Label(ABOUT);
        about.getStyleClass().add("menu-about");
        about.setWrapText(true);
        about.setMaxWidth(720);
        about.setMinHeight(Region.USE_PREF_SIZE);
        about.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox modes = new HBox(28,
                card(team, "PLAY", "Choose a survivor and walk the island.\nThe algorithms can help you.", () -> {
                    session.mode = Session.Mode.PLAY;
                    onStart.run();
                }),
                card(robot, "AI AGENT", "Pick an algorithm. The robot searches,\nshows its route and walks it itself.", () -> {
                    session.mode = Session.Mode.AGENT;
                    onQuick.run();
                }));
        modes.setAlignment(Pos.CENTER);
        HBox small = new HBox(16, smallButton("HOW TO PLAY", this::showHow), smallButton("QUIT", onQuit));
        small.setAlignment(Pos.CENTER);

        VBox menu = new VBox(14, title, sub, about, modes, small);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(8, 20, 30, 20));

        Label credit = new Label("World art: Ninja Adventure by Pixel-boy & AAA (CC0)");
        credit.getStyleClass().add("hud-hint");
        credit.setMouseTransparent(true);
        howOverlay.getStyleClass().add("results-overlay");
        howOverlay.setVisible(false);

        getChildren().addAll(background, shade, menu, credit, howOverlay);
        StackPane.setAlignment(credit, Pos.BOTTOM_LEFT);
        StackPane.setMargin(credit, new Insets(0, 0, 10, 14));
        select(0);
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frame((now - t0) / 1e9);
            }
        };
        loop.start();
    }

    private Button card(Canvas art, String name, String text, Runnable action) {
        Label heading = new Label(name);
        heading.getStyleClass().add("menu-card-title");
        Label body = new Label(text);
        body.getStyleClass().add("menu-card-text");
        VBox content = new VBox(8, art, heading, body);
        content.setAlignment(Pos.CENTER);
        Button b = new Button();
        b.setGraphic(content);
        b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        b.getStyleClass().add("menu-card");
        b.setFocusTraversable(false);
        int index = cards.size();
        b.setOnMouseEntered(e -> select(index));
        b.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            action.run();
        });
        cards.add(b);
        return b;
    }

    private Button smallButton(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("menu-small");
        b.setFocusTraversable(false);
        b.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            action.run();
        });
        return b;
    }

    private void select(int index) {
        selected = index;
        for (int i = 0; i < cards.size(); i++) {
            Button b = cards.get(i);
            b.pseudoClassStateChanged(PseudoClass.getPseudoClass("chosen"), i == index);
            b.setScaleX(i == index ? 1.04 : 1);
            b.setScaleY(i == index ? 1.04 : 1);
        }
    }

    private void showHow() {
        howOverlay.getChildren().setAll(HowToPlay.card(() -> howOverlay.setVisible(false)));
        howOverlay.setVisible(true);
    }

    /** Left/Right choose a mode, Enter starts it, H opens How To Play and Esc closes it. */
    void onKey(KeyEvent e) {
        KeyCode k = e.getCode();
        if (howOverlay.isVisible()) {
            if (k == KeyCode.ESCAPE || k == KeyCode.H || k == KeyCode.ENTER) {
                howOverlay.setVisible(false);
            }
        } else if (k == KeyCode.LEFT || k == KeyCode.A) {
            select(0);
        } else if (k == KeyCode.RIGHT || k == KeyCode.D) {
            select(1);
        } else if (k == KeyCode.ENTER || k == KeyCode.SPACE) {
            cards.get(selected).fire();
        } else if (k == KeyCode.H) {
            showHow();
        } else {
            return;
        }
        e.consume();
    }

    void stop() {
        loop.stop();
    }

    private void frame(double t) {
        int w = (int) background.getWidth(), h = (int) background.getHeight();
        if (w < 40 || h < 40) {
            return;
        }
        title.setTranslateY(Math.round(Math.sin(t * 1.6) * 3));
        int zoom = 2;
        cam.setView(w / zoom, h / zoom);
        cam.centerOn(330 + 130 * Math.sin(t * .06), 300 + 45 * Math.cos(t * .045));
        renderer.render(background.getGraphicsContext2D(), cam, zoom, new IslandRenderer.FrameState(t, Mood.GOLDEN, -500, -500,
                Direction.DOWN, false, 0, false, session.characters.get(0), 0, null, Set.of(), List.of()));
        drawTeam(t);
        drawRobot(t);
    }

    /** The survivors standing side by side on the PLAY card. */
    private void drawTeam(double t) {
        GraphicsContext g = team.getGraphicsContext2D();
        g.clearRect(0, 0, team.getWidth(), team.getHeight());
        g.setImageSmoothing(false);
        List<CharacterSpec> heroes = session.characters.size() > 1 ? session.characters.subList(1, session.characters.size()) : session.characters;
        int n = heroes.size(), scale = 2, cw = CharacterPainter.W * scale, ch = CharacterPainter.H * scale;
        double step = Math.min(cw + 8, (team.getWidth() - cw) / Math.max(1, n - 1));
        double left = (team.getWidth() - (cw + (n - 1) * step)) / 2;
        for (int i = 0; i < n; i++) {
            CharacterSpec spec = heroes.get(i);
            int frame = (int) Math.floor(t / .6 + i * .5) & 1;
            boolean blink = ((t + i) % 3.4) < .12;
            Image img = images.computeIfAbsent(spec.id() + ":" + frame + ":" + blink,
                    k -> SpriteImages.of(CharacterPainter.frame(spec, 0, Direction.DOWN, false, frame, blink)));
            double x = left + i * step, y = team.getHeight() - ch - 2;
            g.setFill(Color.rgb(0, 0, 0, .35));
            g.fillOval(x + cw / 2.0 - 22, y + ch - 11, 44, 10);
            g.drawImage(img, x, y, cw, ch);
        }
    }

    /** The silver robot hovering on the AI AGENT card. */
    private void drawRobot(double t) {
        GraphicsContext g = robot.getGraphicsContext2D();
        g.clearRect(0, 0, robot.getWidth(), robot.getHeight());
        g.setImageSmoothing(false);
        Image img = images.computeIfAbsent("robot", k -> SpriteImages.of(RobotSprites.frame(Direction.DOWN, false, 0)));
        double size = 128, x = (robot.getWidth() - size) / 2, hover = Math.round(Math.sin(t * 2.4) * 3);
        g.setFill(Color.rgb(0, 0, 0, .35));
        g.fillOval(x + 24, robot.getHeight() - 15, size - 48, 11);
        g.drawImage(img, x, 2 + hover, size, size);
    }
}
