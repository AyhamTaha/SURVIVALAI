package com.surviveai.ui;

import com.surviveai.render.PackText;
import com.surviveai.rules.EnemyController;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** One card that explains the goal, the two modes, the keys, the rules and the algorithms. */
final class HowToPlay {
    private HowToPlay() {}

    static Region card(Runnable onClose) {
        VBox left = new VBox(10,
                section("THE GOAL", "Reach the exit of the island before your energy runs out."),
                section("TWO WAYS TO PLAY", """
                        PLAY: choose a survivor and walk. Ask the algorithms for help.
                        AI AGENT: pick an algorithm. The robot searches, shows its route and walks it by itself."""),
                section("RULES", "Every move costs 1 energy. Food gives some back.\n"
                        + "Levels 2-4 can have a monster. It takes one step for every " + EnemyController.MOVE_EVERY
                        + " of yours.\nIts touch costs " + EnemyController.DAMAGE + " energy, then it is dizzy for "
                        + EnemyController.STUN_TURNS + " turns."));
        VBox right = new VBox(10,
                section("KEYS", """
                        Arrows / WASD   move (PLAY mode)
                        1 2 3 4 5       run BFS, DFS, Greedy, A*, IDS
                        Enter           walk the shown path (PLAY mode)
                        H hint      R restart     Esc pause
                        Tab AI panel    Z zoom    C center
                        M light         N sound""" + (Sounds.hasVoices() ? "\nV               voices when hit" : "")),
                section("THE ALGORITHMS", """
                        BFS     explores layer by layer. Shortest path.
                        DFS     dives deep first. Path is often long.
                        GREEDY  heads for what looks closest. May detour.
                        A*      cost so far + distance left. Shortest path.
                        IDS     dives to depth 0, 1, 2... Shortest path."""),
                section("COLOURS", "Tinted cells: explored. Dots: waiting (frontier).\nWhite line: final path."));
        HBox columns = new HBox(28, left, right);
        Button close = new Button("BACK");
        close.setFocusTraversable(false);
        close.setOnAction(e -> onClose.run());
        close.setMinWidth(160);
        VBox box = new VBox(14, PackText.headline("HOW TO PLAY", 24, Color.rgb(242, 193, 78)), columns, close);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("results-card");
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return box;
    }

    private static VBox section(String title, String text) {
        Label head = new Label(title);
        head.getStyleClass().add("how-title");
        Label body = new Label(text);
        body.getStyleClass().add("how-text");
        body.setWrapText(true);
        body.setMaxWidth(340);
        body.setMinHeight(Region.USE_PREF_SIZE);
        return new VBox(4, head, body);
    }
}
