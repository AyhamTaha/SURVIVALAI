package com.surviveai.ui;

import com.surviveai.character.CharacterSpec;
import com.surviveai.model.Direction;
import com.surviveai.render.IslandRenderer;
import com.surviveai.render.PackText;
import com.surviveai.render.SpriteImages;
import com.surviveai.visual.Camera;
import com.surviveai.visual.CharacterPainter;
import com.surviveai.visual.Mood;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Main menu: the island slowly panning behind the title, with the team standing in front. */
final class MainMenuView extends StackPane {

    private final Session session;
    private final IslandRenderer renderer;
    private final Camera cam = new Camera();
    private final Canvas background = new Canvas();
    private final Canvas heroes = new Canvas(640, 330);
    private final Map<String, Image> images = new HashMap<>();
    private final AnimationTimer loop;
    private final Canvas title;
    private final long t0 = System.nanoTime();

    MainMenuView(Session session, Runnable onStart, Runnable onQuick, Runnable onQuit) {
        this.session = session;
        var island = session.levels.get(session.levels.size() - 1);
        renderer = new IslandRenderer(island.map(), island.terrain());
        cam.setWorld(renderer.worldWidth(), renderer.worldHeight());
        getStyleClass().add("menu-root");

        Region shade = new Region();
        shade.getStyleClass().add("menu-shade");
        shade.setMouseTransparent(true);

        Canvas title = PackText.headline("SURVIVE: AI", 58, Color.rgb(242, 193, 78));
        this.title = title;
        Label sub = new Label("FIND THE WAY OFF THE ISLAND.\nWATCH THE ALGORITHMS THINK.");
        sub.getStyleClass().add("menu-sub");
        Button start = menuButton("PLAY", () -> {
            session.mode = Session.Mode.PLAY;
            onStart.run();
        });
        Button quick = menuButton("AI AGENT", () -> {
            session.mode = Session.Mode.AGENT;
            onQuick.run();
        });
        Button quit = menuButton("QUIT", onQuit);
        Label team = new Label("BFS  -  DFS  -  GREEDY BEST-FIRST  -  A*");
        team.getStyleClass().add("hud-hint");
        VBox menu = new VBox(12, title, sub, spacer(14), start, quick, quit, spacer(10), team);
        menu.setAlignment(Pos.TOP_LEFT);
        menu.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        menu.setPadding(new Insets(48, 0, 0, 56));

        heroes.setMouseTransparent(true);
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());
        getChildren().addAll(background, shade, heroes, menu);
        Label credit = new Label("World art: Ninja Adventure by Pixel-boy & AAA (CC0)");
        credit.getStyleClass().add("hud-hint");
        credit.setMouseTransparent(true);
        getChildren().add(credit);
        StackPane.setAlignment(credit, Pos.BOTTOM_LEFT);
        StackPane.setMargin(credit, new Insets(0, 0, 14, 56));
        StackPane.setAlignment(menu, Pos.TOP_LEFT);
        StackPane.setAlignment(heroes, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(heroes, new Insets(0, 24, 20, 0));
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frame((now - t0) / 1e9);
            }
        };
        loop.start();
    }

    private static Region spacer(double h) {
        Region r = new Region();
        r.setMinHeight(h);
        return r;
    }

    private Button menuButton(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("menu-btn");
        b.setOnAction(e -> {
            session.sounds.play(Sounds.Cue.CLICK);
            action.run();
        });
        b.setFocusTraversable(false);
        return b;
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
        GraphicsContext g = heroes.getGraphicsContext2D();
        g.clearRect(0, 0, heroes.getWidth(), heroes.getHeight());
        g.setImageSmoothing(false);
        List<CharacterSpec> team = session.characters.size() > 1 ? session.characters.subList(1, session.characters.size()) : session.characters;
        int n = team.size(), scale = 4, cw = CharacterPainter.W * scale, ch = CharacterPainter.H * scale;
        double step = Math.min(cw + 6, (heroes.getWidth() - cw) / Math.max(1, n - 1));
        for (int i = 0; i < n; i++) {
            CharacterSpec spec = team.get(i);
            int frame = (int) Math.floor(t / .6 + i * .5) & 1;
            boolean blink = ((t + i) % 3.4) < .12;
            Image img = images.computeIfAbsent(spec.id() + ":" + frame + ":" + blink,
                    k -> SpriteImages.of(CharacterPainter.frame(spec, 0, Direction.DOWN, false, frame, blink)));
            double x = heroes.getWidth() - cw - (n - 1 - i) * step, y = heroes.getHeight() - ch - 6 + (i % 2) * 4;
            g.setFill(Color.rgb(0, 0, 0, .3));
            g.fillOval(x + cw / 2.0 - 40, y + ch - 20, 80, 16);
            g.drawImage(img, x, y, cw, ch);
        }
    }
}
