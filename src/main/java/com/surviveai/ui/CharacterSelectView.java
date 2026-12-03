package com.surviveai.ui;

import com.surviveai.character.CharacterSpec;
import com.surviveai.character.OutfitType;
import com.surviveai.model.Direction;
import com.surviveai.render.PackText;
import com.surviveai.render.SpriteImages;
import com.surviveai.visual.CharacterPainter;
import com.surviveai.visual.PortraitPainter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Survivor selection: cards on the left, a large turntable preview (walking in all four directions) on the right. */
final class CharacterSelectView extends BorderPane {

    private final Session session;
    private final Canvas preview = new Canvas(400, 300);
    private static final Color[] CARD_COLORS = {Color.web("#6b6f7d"), Color.web("#8a3a42"), Color.web("#2f7f8c"),
            Color.web("#b4762e"), Color.web("#4d6e3c")};
    private final List<VBox> cards = new ArrayList<>();
    private final HBox outfitButtons = new HBox(8);
    private final Label name = new Label();
    private final Label details = new Label();
    private final Map<String, Image> images = new HashMap<>();
    private final AnimationTimer loop;
    private final long t0 = System.nanoTime();

    CharacterSelectView(Session session, Runnable onBack, Runnable onConfirm) {
        this.session = session;
        getStyleClass().add("select-root");
        var title = PackText.headline("CHOOSE YOUR SURVIVOR", 32, Color.rgb(242, 193, 78));
        BorderPane.setAlignment(title, Pos.CENTER);
        BorderPane.setMargin(title, new Insets(22, 0, 8, 0));
        setTop(title);

        FlowPane grid = new FlowPane(16, 16);
        grid.setPrefWrapLength(420);
        grid.setPadding(new Insets(10, 20, 10, 40));
        for (int i = 0; i < session.characters.size(); i++) {
            int index = i;
            VBox card = card(session.characters.get(i), cardColor(session.characters.get(i)));
            card.setOnMouseClicked(e -> select(index));
            cards.add(card);
            grid.getChildren().add(card);
        }
        setLeft(grid);

        name.getStyleClass().add("select-name");
        details.getStyleClass().add("hud-text");
        details.setWrapText(true);
        details.setMaxWidth(300);
        preview.getStyleClass().add("select-preview");
        VBox right = new VBox(12, preview, name, details, outfitButtons);
        right.setAlignment(Pos.TOP_CENTER);
        right.setPadding(new Insets(10, 40, 10, 20));
        StackPane rightPane = new StackPane(right);
        rightPane.getStyleClass().add("select-panel");
        BorderPane.setMargin(rightPane, new Insets(10, 40, 10, 10));
        setCenter(rightPane);

        Button back = new Button("< BACK");
        back.setOnAction(e -> onBack.run());
        Button confirm = new Button("CONFIRM");
        confirm.getStyleClass().add("primary");
        confirm.setOnAction(e -> onConfirm.run());
        Region fill = new Region();
        HBox.setHgrow(fill, javafx.scene.layout.Priority.ALWAYS);
        HBox bottom = new HBox(10, back, fill, confirm);
        bottom.setPadding(new Insets(10, 40, 24, 40));
        setBottom(bottom);

        select(session.character);
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frame((now - t0) / 1e9);
            }
        };
        loop.start();
    }

    void stop() {
        loop.stop();
    }

    /** Each survivor keeps the same colour; unknown ids use the neutral one. */
    private static Color cardColor(CharacterSpec spec) {
        return CARD_COLORS[com.surviveai.character.CharacterSpecs.TEAM_IDS.indexOf(spec.id()) + 1];
    }

    private static void backdrop(GraphicsContext g, Color color, double x, double y, double w, double h) {
        g.setFill(new javafx.scene.paint.LinearGradient(0, 0, 0, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, color.brighter()), new javafx.scene.paint.Stop(1, color.darker().darker())));
        g.fillRect(x, y, w, h);
    }

    private VBox card(CharacterSpec spec, Color color) {
        Canvas c = new Canvas(96, 96);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setImageSmoothing(false);
        backdrop(g, color, 0, 0, 96, 96);
        g.drawImage(SpriteImages.of(PortraitPainter.paint(spec, 0)), 4, 4);
        Label n = new Label(spec.name().toUpperCase());
        n.getStyleClass().add("hud-name");
        VBox box = new VBox(8, c, n);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("select-card");
        box.setPrefWidth(120);
        return box;
    }

    private void select(int index) {
        session.character = index;
        session.outfit = 0;
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).getStyleClass().remove("select-card-on");
            if (i == index) {
                cards.get(i).getStyleClass().add("select-card-on");
            }
        }
        CharacterSpec spec = session.spec();
        name.setText(spec.name().toUpperCase());
        details.setText(describe(spec));
        outfitButtons.getChildren().clear();
        outfitButtons.setAlignment(Pos.CENTER);
        for (int i = 0; i < spec.outfits().size(); i++) {
            int o = i;
            Button b = new Button("OUTFIT " + (i + 1));
            b.setFocusTraversable(false);
            b.setOnAction(e -> { session.outfit = o; refreshOutfitButtons(); });
            outfitButtons.getChildren().add(b);
        }
        refreshOutfitButtons();
    }

    private void refreshOutfitButtons() {
        for (int i = 0; i < outfitButtons.getChildren().size(); i++) {
            var b = outfitButtons.getChildren().get(i);
            b.getStyleClass().remove("primary");
            if (i == session.outfit) {
                b.getStyleClass().add("primary");
            }
        }
    }

    private static String describe(CharacterSpec s) {
        StringBuilder sb = new StringBuilder();
        for (OutfitType o : s.outfits()) {
            sb.append(o.name().replace('_', ' ')).append(" / ");
        }
        sb.setLength(sb.length() - 3);
        return "Outfits: " + sb + "\nWalks and idles in all four directions.";
    }

    private void frame(double t) {
        CharacterSpec spec = session.spec();
        Direction[] dirs = {Direction.DOWN, Direction.RIGHT, Direction.UP, Direction.LEFT};
        int phase = (int) Math.floor(t / 1.8) % 4;
        Direction dir = dirs[phase];
        boolean walking = (t % 1.8) > .35;
        int frame = walking ? (int) Math.floor(t * 6) & 3 : (int) Math.floor(t / .6) & 1;
        boolean blink = !walking && (t % 3.4) < .12;
        String key = spec.id() + ":" + session.outfit + ":" + dir + ":" + walking + ":" + frame + ":" + blink;
        Image img = images.computeIfAbsent(key, k -> SpriteImages.of(CharacterPainter.frame(spec, session.outfit, dir, walking, frame, blink)));
        Image portrait = images.computeIfAbsent("portrait:" + spec.id() + ":" + session.outfit,
                k -> SpriteImages.of(PortraitPainter.paint(spec, session.outfit)));
        GraphicsContext g = preview.getGraphicsContext2D();
        g.setImageSmoothing(false);
        backdrop(g, cardColor(spec), 0, 0, 248, 300);
        g.setFill(Color.rgb(79, 138, 68));
        g.fillRect(248, 0, 152, 300);
        g.setFill(Color.rgb(104, 171, 79));
        for (int i = 0; i < 40; i++) {
            g.fillRect(250 + (i * 37) % 146, (i * 53) % 296 + 2, 3, 3);
        }
        int breathe = (int) Math.floor(t / .7) & 1;
        g.drawImage(portrait, 36, 300 - PortraitPainter.H * 2 - breathe * 2, PortraitPainter.W * 2, PortraitPainter.H * 2 + breathe * 2);
        int scale = 4, w = CharacterPainter.W * scale, h = CharacterPainter.H * scale;
        g.setFill(Color.rgb(20, 40, 16, .35));
        g.fillOval(324 - 44, 300 - 40, 88, 20);
        g.drawImage(img, 324 - w / 2.0, 300 - h - 18, w, h);
    }
}
