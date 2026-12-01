package com.surviveai.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Side drawer around the AI panel: a slim handle that is always visible and a body that slides open and closed,
 * giving the map the full width when closed. Playback is paused when the drawer closes.
 */
final class AiDrawer extends HBox {

    private static final double OPEN_WIDTH = 276;

    private final AiPanel panel;
    private final StackPane holder;
    private final Button handle = new Button();
    private boolean open = true;
    private Timeline animation;
    private final Runnable onChanged;

    AiDrawer(AiPanel panel, Runnable onChanged) {
        this.panel = panel;
        this.onChanged = onChanged;
        holder = new StackPane(panel);
        holder.setMinWidth(0);
        holder.setPrefWidth(OPEN_WIDTH);
        holder.setMaxWidth(OPEN_WIDTH);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(holder.widthProperty());
        clip.heightProperty().bind(holder.heightProperty());
        holder.setClip(clip);
        panel.setMinWidth(OPEN_WIDTH);
        panel.setPrefWidth(OPEN_WIDTH);
        panel.setMaxWidth(OPEN_WIDTH);
        handle.getStyleClass().add("drawer-handle");
        handle.setFocusTraversable(false);
        handle.setOnAction(e -> toggle());
        handle.setMaxHeight(Double.MAX_VALUE);
        refreshHandle();
        getChildren().addAll(handle, holder);
    }

    boolean isOpen() {
        return open;
    }

    void toggle() {
        open = !open;
        if (!open) {
            panel.pause();
        }
        if (animation != null) {
            animation.stop();
        }
        double target = open ? OPEN_WIDTH : 0;
        animation = new Timeline(new KeyFrame(Duration.millis(230),
                new KeyValue(holder.prefWidthProperty(), target, Interpolator.EASE_BOTH),
                new KeyValue(holder.maxWidthProperty(), target, Interpolator.EASE_BOTH)));
        animation.play();
        refreshHandle();
        onChanged.run();
    }

    private void refreshHandle() {
        handle.setText(open ? "AI\n>>" : "AI\n<<");
    }
}
