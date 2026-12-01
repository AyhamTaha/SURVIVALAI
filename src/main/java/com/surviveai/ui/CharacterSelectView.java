package com.surviveai.ui;

import com.surviveai.character.CharacterSpec;
import com.surviveai.character.OutfitType;
import com.surviveai.model.Direction;
import com.surviveai.render.SpriteImages;
import com.surviveai.visual.CharacterPainter;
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
    private final Canvas preview = new Canvas(300, 400);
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
        Label title = new Label("CHOOSE YOUR SURVIVOR");
        title.getStyleClass().add("select-title");
        BorderPane.setAlignment(title, Pos.CENTER);
        BorderPane.setMargin(title, new Insets(22, 0, 8, 0));
        setTop(title);

        FlowPane grid = new FlowPane(16, 16);
        grid.setPrefWrapLength(420);
        grid.setPadding(new Insets(10, 20, 10, 40));
        for (int i = 0; i < session.characters.size(); i++) {
            int index = i;
            VBox card = card(session.characters.get(i));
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

    private VBox card(CharacterSpec spec) {
        Canvas c = new Canvas(88, 96);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setImageSmoothing(false);
        g.setFill(Color.rgb(79, 138, 68));
        g.fillRect(0, 0, 88, 96);
        Image face = SpriteImages.of(CharacterPainter.frame(spec, 0, Direction.DOWN, false, 0, false));
        g.drawImage(face, 6, 2, 22, 24, 0, 0, 88, 96);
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
        GraphicsContext g = preview.getGraphicsContext2D();
        g.setImageSmoothing(false);
        g.setFill(Color.rgb(79, 138, 68));
        g.fillRect(0, 0, preview.getWidth(), preview.getHeight());
        g.setFill(Color.rgb(104, 171, 79));
        for (int i = 0; i < 90; i++) {
            g.fillRect((i * 37) % 296 + 2, (i * 53) % 396 + 2, 3, 3);
        }
        int scale = 6, w = CharacterPainter.W * scale, h = CharacterPainter.H * scale;
        g.setFill(Color.rgb(20, 40, 16, .35));
        g.fillOval(preview.getWidth() / 2 - 56, preview.getHeight() - 70, 112, 26);
        g.drawImage(img, (preview.getWidth() - w) / 2, preview.getHeight() - h - 30, w, h);
    }
}
