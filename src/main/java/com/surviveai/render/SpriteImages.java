package com.surviveai.render;

import com.surviveai.visual.Sprite;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

/** Converts painted sprites to JavaFX images. */
public final class SpriteImages {
    private SpriteImages() {}

    public static Image of(Sprite s) {
        WritableImage w = new WritableImage(s.width(), s.height());
        w.getPixelWriter().setPixels(0, 0, s.width(), s.height(), PixelFormat.getIntArgbInstance(), s.argb(), 0, s.width());
        return w;
    }
}
