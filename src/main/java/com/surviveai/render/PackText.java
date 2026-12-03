package com.surviveai.render;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Headline text in the pixel font of the art pack. The font has practically no space glyph, so text is always
 * drawn word by word with our own gap.
 */
public final class PackText {
    private PackText() {}

    private static final Map<Double, Font> FONTS = new HashMap<>();

    public static Font font(double size) {
        return FONTS.computeIfAbsent(size, s -> {
            try (InputStream in = PackText.class.getResourceAsStream("/pack/font/NormalFont.ttf")) {
                Font f = in == null ? null : Font.loadFont(in, s);
                return f != null ? f : Font.font("Consolas", FontWeight.BOLD, s);
            } catch (java.io.IOException e) {
                return Font.font("Consolas", FontWeight.BOLD, s);
            }
        });
    }

    private static double wordWidth(String word, double size) {
        Text t = new Text(word);
        t.setFont(font(size));
        return t.getLayoutBounds().getWidth();
    }

    private static double gap(double size) {
        return size * .45;
    }

    public static double width(String text, double size) {
        double w = 0;
        for (String word : text.trim().split(" +")) {
            w += wordWidth(word, size) + gap(size);
        }
        return Math.max(0, w - gap(size));
    }

    /** Draws with the current fill; y is the baseline (or whatever the context's text baseline says). */
    public static void draw(GraphicsContext g, String text, double x, double y, double size) {
        g.setFont(font(size));
        for (String word : text.trim().split(" +")) {
            g.fillText(word, x, y);
            x += wordWidth(word, size) + gap(size);
        }
    }

    /** A canvas holding one headline with a hard drop shadow, ready to put in a layout. */
    public static Canvas headline(String text, double size, Color color) {
        double drop = Math.max(2, size / 12);
        Canvas c = new Canvas(Math.ceil(width(text, size) + drop + 4), Math.ceil(size * 1.35 + drop));
        GraphicsContext g = c.getGraphicsContext2D();
        g.setTextBaseline(VPos.TOP);
        g.setFill(Color.rgb(35, 18, 8, .9));
        draw(g, text, drop + 1, drop, size);
        g.setFill(color);
        draw(g, text, 1, 0, size);
        return c;
    }
}
