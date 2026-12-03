package com.surviveai.render;

import com.surviveai.visual.Footprint;
import com.surviveai.visual.Noise;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Little moving decorations. Drawing only: everything is worked out from the time and from what already happened,
 * so nothing here can change a rule or a search. Coordinates are world pixels unless a camera offset is given.
 */
final class Effects {
    private Effects() {}

    private static final double DUST = .45;
    private static final double BURST = .7;
    private static final int DROPS = 110;

    /** Puffs kicked up where a foot has just left the ground. */
    static void dust(GraphicsContext g, double t, List<Footprint> prints, int cx, int cy) {
        for (Footprint f : prints) {
            double age = t - f.born();
            if (age < 0 || age >= DUST) {
                continue;
            }
            double k = age / DUST, size = 5 - 3 * k;
            g.setFill(Color.rgb(232, 210, 166, .7 * (1 - k)));
            for (int i = -1; i <= 1; i++) {
                double x = f.x() - cx + i * (4 + 9 * k), y = f.y() - cy - 5 * k - (i == 0 ? 3 : 0);
                g.fillRect(Math.round(x - size / 2), Math.round(y - size / 2), Math.round(size), Math.round(size));
            }
        }
    }

    /** Small stars blinking around a piece of food, so it reads as something to pick up. */
    static void twinkle(GraphicsContext g, double t, double x, double y, int seed) {
        double[][] spots = {{-13, -22}, {12, -17}, {3, -29}};
        for (int i = 0; i < spots.length; i++) {
            double wave = Math.sin(t * 3.2 + seed * 1.7 + i * 2.1);
            if (wave > .35) {
                star(g, x + spots[i][0], y + spots[i][1], wave > .8 ? 4 : 2, 1);
            }
        }
    }

    /** The flash of stars when food is eaten; draws nothing once it is over. */
    static void burst(GraphicsContext g, double age, double x, double y) {
        if (age < 0 || age >= BURST) {
            return;
        }
        double k = age / BURST;
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4, r = 8 + 34 * k;
            star(g, x + Math.cos(angle) * r, y - 14 + Math.sin(angle) * r * .8, i % 2 == 0 ? 4 : 3, 1 - k);
        }
    }

    private static void star(GraphicsContext g, double x, double y, int arm, double alpha) {
        double sx = Math.round(x), sy = Math.round(y);
        g.setFill(Color.rgb(90, 60, 0, .7 * alpha));
        g.fillRect(sx - arm - 1, sy - 1, 2 * arm + 3, 3);
        g.fillRect(sx - 1, sy - arm - 1, 3, 2 * arm + 3);
        g.setFill(Color.rgb(255, 244, 150, alpha));
        g.fillRect(sx - arm, sy, 2 * arm + 1, 1);
        g.fillRect(sx, sy - arm, 1, 2 * arm + 1);
    }

    /** A flickering light and rising sparks over a campfire. */
    static void campfire(GraphicsContext g, double t, double x, double y, boolean night) {
        double flicker = Math.sin(t * 11) * 3 + Math.sin(t * 17 + 1) * 2, r = (night ? 84 : 40) + flicker;
        g.setGlobalBlendMode(BlendMode.ADD);
        g.setFill(new RadialGradient(0, 0, x, y, r, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 146, 44, night ? .6 : .24)), new Stop(1, Color.rgb(255, 140, 40, 0))));
        g.fillOval(x - r, y - r, 2 * r, 2 * r);
        g.setGlobalBlendMode(BlendMode.SRC_OVER);
        for (int i = 0; i < 7; i++) {
            double phase = (t * .65 + i / 7.0) % 1;
            g.setFill(Color.rgb(255, (int) (220 - 130 * phase), 60, 1 - phase));
            g.fillRect(Math.round(x + Math.sin(t * 3 + i * 2.4) * (3 + 7 * phase)), Math.round(y - 6 - phase * 40), 2, 2);
        }
    }

    /** A red glow that keeps the monster visible in the dark. */
    static void menace(GraphicsContext g, double t, double x, double y) {
        double r = 30 + Math.sin(t * 4) * 3;
        g.setGlobalBlendMode(BlendMode.ADD);
        g.setFill(new RadialGradient(0, 0, x, y, r, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 50, 50, .55)), new Stop(1, Color.rgb(255, 40, 40, 0))));
        g.fillOval(x - r, y - r, 2 * r, 2 * r);
        g.setGlobalBlendMode(BlendMode.SRC_OVER);
    }

    /** The point {@code cells} steps along the polyline, starting over after its last point. */
    static double[] along(double[] xs, double[] ys, double cells) {
        int segments = xs.length - 1;
        double at = cells % segments;
        int i = (int) at;
        double k = at - i;
        return new double[] {xs[i] + (xs[i + 1] - xs[i]) * k, ys[i] + (ys[i + 1] - ys[i]) * k};
    }

    /** The found path: a breathing glow in the algorithm's colour, a marching line and a spark running to the goal. */
    static void path(GraphicsContext g, double t, double[] xs, double[] ys, Color accent) {
        g.setStroke(accent.deriveColor(0, 1, 1, .28 + .14 * Math.sin(t * 4)));
        g.setLineWidth(15);
        g.strokePolyline(xs, ys, xs.length);
        g.setStroke(Color.rgb(20, 20, 30, .85));
        g.setLineWidth(7);
        g.strokePolyline(xs, ys, xs.length);
        g.setStroke(Color.rgb(255, 246, 214));
        g.setLineWidth(3);
        g.setLineDashes(6, 4);
        g.setLineDashOffset(-t * 14);
        g.strokePolyline(xs, ys, xs.length);
        g.setLineDashes();
        g.setLineDashOffset(0);
        double[] spark = along(xs, ys, t * 7);
        g.setFill(accent.deriveColor(0, 1, 1.2, .55));
        g.fillOval(spark[0] - 8, spark[1] - 8, 16, 16);
        g.setFill(Color.WHITE);
        g.fillOval(spark[0] - 4, spark[1] - 4, 8, 8);
    }

    /** Where rain drop number {@code i} is, in view pixels. */
    static double[] drop(int i, double t, int vw, int vh) {
        double x = Math.floorMod((long) (Noise.hash(i, 3, 9) * (vw + 60) - t * 80), (long) (vw + 60)) - 30;
        double y = (Noise.hash(i, 4, 9) * (vh + 20) + t * (250 + 90 * Noise.hash(i, 5, 9))) % (vh + 20) - 10;
        return new double[] {x, y};
    }

    static void rain(GraphicsContext g, double t, int vw, int vh) {
        g.setGlobalBlendMode(BlendMode.MULTIPLY);
        g.setFill(Color.rgb(168, 186, 216));
        g.fillRect(0, 0, vw, vh);
        g.setGlobalBlendMode(BlendMode.SRC_OVER);
        g.setLineWidth(1);
        g.setStroke(Color.rgb(205, 228, 255, .6));
        for (int i = 0; i < DROPS; i++) {
            double[] d = drop(i, t, vw, vh);
            g.strokeLine(d[0], d[1], d[0] - 3, d[1] + 10);
        }
        for (int i = 0; i < 26; i++) {
            double life = (t * 1.7 + Noise.hash(i, 6, 9)) % 1;
            long round = (long) Math.floor(t * 1.7 + Noise.hash(i, 6, 9));
            double x = Noise.hash(i, (int) (round % 97), 10) * vw, y = Noise.hash(i, (int) (round % 89), 11) * vh;
            g.setStroke(Color.rgb(215, 236, 255, .5 * (1 - life)));
            g.strokeOval(x - 5 * life, y - 2 * life, 10 * life, 4 * life);
        }
    }

    /** Banks of mist drifting over the island; thin enough to see the cells through them. */
    static void fog(GraphicsContext g, double t, int vw, int vh, int cx, int cy, int worldW, int worldH) {
        g.setFill(Color.rgb(214, 226, 232, .13));
        g.fillRect(0, 0, vw, vh);
        for (int i = 0; i < 14; i++) {
            double span = worldW + 360;
            double x = (Noise.hash(i, 7, 9) * span + t * (7 + 6 * Noise.hash(i, 8, 9))) % span - 180 - cx;
            double y = Noise.hash(i, 9, 9) * worldH + Math.sin(t * .3 + i) * 14 - cy;
            double r = 90 + 70 * Noise.hash(i, 10, 9);
            if (x < -r || y < -r || x > vw + r || y > vh + r) {
                continue;
            }
            g.setFill(new RadialGradient(0, 0, x, y, r, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(232, 240, 244, .42)), new Stop(1, Color.rgb(232, 240, 244, 0))));
            g.fillOval(x - r, y - r * .6, 2 * r, 1.2 * r);
        }
    }
}
