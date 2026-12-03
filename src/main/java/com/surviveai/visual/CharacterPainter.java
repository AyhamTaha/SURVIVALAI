package com.surviveai.visual;

import static com.surviveai.visual.Brush.INK;
import static com.surviveai.visual.Brush.alpha;
import static com.surviveai.visual.Brush.cel;
import static com.surviveai.visual.Brush.fill;
import static com.surviveai.visual.Brush.graphics;
import static com.surviveai.visual.Brush.image;
import static com.surviveai.visual.Brush.line;
import static com.surviveai.visual.Brush.mix;
import static com.surviveai.visual.Brush.poly;
import static com.surviveai.visual.Brush.put;
import static com.surviveai.visual.Brush.px;
import static com.surviveai.visual.Brush.rgb;
import static com.surviveai.visual.Brush.smooth;
import static com.surviveai.visual.Brush.speckle;

import com.surviveai.character.CharacterSpec;
import com.surviveai.character.HairStyle;
import com.surviveai.character.OutfitType;
import com.surviveai.model.Direction;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/**
 * Paints the small walking hero from a {@link CharacterSpec}: a big-headed pixel figure in four directions (left is
 * the mirror of right), a 2-frame idle (breathing; blinking is chosen by the caller) and a 4-frame walk cycle.
 * Drawn by code with cel shading and a dark outline. WHO it looks like comes only from the spec data. No JavaFX.
 */
public final class CharacterPainter {

    public static final int W = 32;
    public static final int H = 64;
    public static final int ANCHOR_X = 16;
    public static final int ANCHOR_Y = 61;
    private static final int HEAD_Y = 12;
    private static final int HEAD_H = 34;

    private final HeroLook k;
    private final CharacterSpec s;
    /** 0 standing, 1 first step, 2 second step. */
    private final int step;
    private final int bob;
    private final boolean blink;
    private BufferedImage out;
    private BufferedImage layer;
    private Graphics2D g;

    private CharacterPainter(HeroLook look, int step, int bob, boolean blink) {
        this.k = look;
        this.s = look.spec();
        this.step = step;
        this.bob = bob;
        this.blink = blink;
    }

    /**
     * @param walking true for the 4-frame walk cycle (frame 0..3), false for the 2-frame idle (frame 0..1)
     * @param blink   close the eyes in this frame
     */
    public static Sprite frame(CharacterSpec spec, int outfitIndex, Direction facing, boolean walking, int frame, boolean blink) {
        int f = frame & 3;
        int step = !walking ? 0 : f == 0 ? 1 : f == 2 ? 2 : 0;
        int bob = walking ? (step == 0 ? 0 : -1) : -(frame & 1);
        CharacterPainter p = new CharacterPainter(HeroLook.of(spec, outfitIndex), step, bob, blink);
        int dir = switch (facing) {
            case DOWN -> 0;
            case UP -> 2;
            case LEFT, RIGHT -> 1;
        };
        Sprite s = Brush.sprite(p.figure(dir), ANCHOR_X, ANCHOR_Y);
        if (facing != Direction.LEFT) {
            return s;
        }
        return new Sprite(W, H, ANCHOR_X, ANCHOR_Y, new PixelCanvas(W, H, s.argb()).flipped().data());
    }

    private void layer(int h) {
        layer = image(W, h);
        g = graphics(layer);
    }

    private void done() {
        g.dispose();
        put(out, layer);
    }

    // ---------------------------------------------------------------- body
    private BufferedImage figure(int dir) {
        out = image(W, H);
        legs(dir);
        torso(dir);
        arms(dir);
        BufferedImage figure = out;
        BufferedImage head = head(dir);
        Graphics2D q = graphics(figure);
        q.drawImage(head, 0, HEAD_Y + bob, null);
        q.dispose();
        return figure;
    }

    private void legs(int dir) {
        Color pants = k.pants(), shoe = k.shoes();
        layer(H);
        if (dir == 1) {
            int a = step == 0 ? 0 : step == 1 ? 3 : -3;
            px(g, mix(pants, INK, .3), 14 - a, 52, 4, 7);
            px(g, mix(shoe, INK, .3), 14 - a, 58, 5, 3);
            px(g, pants, 14 + a, 52, 4, 7);
            px(g, shoe, 14 + a, 58, 6, 3);
        } else {
            int up1 = step == 1 ? 2 : 0, up2 = step == 2 ? 2 : 0;
            px(g, pants, 11, 52, 4, 7 - up1);
            px(g, shoe, 10, 58 - up1, 5, 3);
            px(g, mix(pants, INK, .2), 17, 52, 4, 7 - up2);
            px(g, mix(shoe, INK, .15), 17, 58 - up2, 5, 3);
        }
        done();
    }

    private int halfBody() {
        return s.torsoWidth() >= 16 ? 7 : 6;
    }

    private void torso(int dir) {
        Color top = k.cloth(), sh = k.clothShadow();
        int bw = halfBody(), t = 42 + bob;
        layer(H);
        if (dir == 1) {
            px(g, top, 12, t, 9, 12);
            px(g, sh, 12, t, 3, 12);
            px(g, sh, 12, t + 10, 9, 2);
            sideDetail(t);
        } else {
            px(g, top, 16 - bw, t, bw * 2, 12);
            px(g, sh, 16 + bw - 3, t + 1, 3, 11);
            px(g, sh, 16 - bw, t + 10, bw * 2, 2);
            if (dir == 0) {
                frontDetail(t);
            } else {
                backDetail(t);
            }
        }
        done();
    }

    private Color cord() {
        return rgb(k.outfit() == OutfitType.HOODIE_CREAM ? 0x8f8368 : 0xb4b4c0);
    }

    private void frontDetail(int t) {
        Color sh = k.clothShadow();
        switch (k.outfit()) {
            case SUIT -> {
                fill(g, poly(12, t, 20, t, 16, t + 8), rgb(0xf4f0ee));
                px(g, rgb(0xb3202c), 15, t + 1, 2, 8);
            }
            case TURTLENECK -> {
                px(g, Color.WHITE, 12, t, 8, 2);
                for (int x = 12; x < 21; x += 3) {
                    px(g, sh, x, t + 4, 1, 6);
                }
            }
            case HOODIE_CREAM, HOODIE_BLACK -> {
                px(g, sh, 11, t + 4, 1, 3);
                px(g, cord(), 13, t + 2, 1, 5);
                px(g, cord(), 18, t + 2, 1, 5);
                px(g, sh, 13, t + 8, 6, 1);
            }
            case LINEN_SHIRT -> {
                px(g, k.skin(), 15, t, 2, 3);
                px(g, sh, 16, t + 3, 1, 8);
                px(g, rgb(0xeef0f6), 15, t + 3, 1, 1);
            }
            case WAFFLE_TEE -> {
                for (int y = t + 2; y < t + 10; y += 2) {
                    px(g, k.clothLight(), 11, y, 10, 1);
                }
                px(g, sh, 13, t, 6, 1);
                line(g, rgb(0x15151a), 1.4, 21, t, 11, t + 11);
            }
            case ZIP_JACKET -> {
                px(g, rgb(0xeceae3), 14, t, 4, 12);
                px(g, sh, 13, t, 1, 12);
                px(g, sh, 18, t, 1, 12);
                px(g, rgb(0xb8bcc6), 13, t + 5, 1, 2);
            }
        }
    }

    private void backDetail(int t) {
        Color sh = k.clothShadow(), li = k.clothLight();
        switch (k.outfit()) {
            case SUIT -> {
                px(g, li, 11, t, 10, 1);
                px(g, sh, 16, t + 3, 1, 9);
            }
            case TURTLENECK -> {
                px(g, li, 12, t, 8, 2);
                for (int x = 11; x < 22; x += 3) {
                    px(g, sh, x, t + 3, 1, 8);
                }
            }
            case HOODIE_CREAM, HOODIE_BLACK -> fill(g, poly(11, t, 21, t, 19, t + 6, 13, t + 6), sh);
            case LINEN_SHIRT -> {
                px(g, li, 12, t, 8, 1);
                px(g, sh, 16, t + 2, 1, 8);
            }
            case WAFFLE_TEE -> {
                for (int y = t + 2; y < t + 10; y += 2) {
                    px(g, li, 11, y, 10, 1);
                }
                line(g, rgb(0x15151a), 1.4, 11, t, 21, t + 11);
            }
            case ZIP_JACKET -> {
                px(g, sh, 12, t, 8, 2);
                px(g, li, 16, t + 3, 1, 8);
            }
        }
    }

    private void sideDetail(int t) {
        Color sh = k.clothShadow(), li = k.clothLight();
        switch (k.outfit()) {
            case SUIT -> {
                px(g, rgb(0xf4f0ee), 19, t, 2, 5);
                px(g, rgb(0xb3202c), 20, t + 1, 1, 6);
            }
            case TURTLENECK -> px(g, Color.WHITE, 15, t, 6, 2);
            case HOODIE_CREAM, HOODIE_BLACK -> {
                fill(g, poly(12, t, 17, t, 14, t + 6, 11, t + 4), sh);
                px(g, cord(), 19, t + 2, 1, 5);
            }
            case LINEN_SHIRT -> {
                px(g, li, 17, t, 4, 1);
                px(g, sh, 20, t + 2, 1, 9);
            }
            case WAFFLE_TEE -> {
                for (int y = t + 2; y < t + 10; y += 2) {
                    px(g, li, 15, y, 6, 1);
                }
                line(g, rgb(0x15151a), 1.4, 20, t, 15, t + 11);
            }
            case ZIP_JACKET -> {
                px(g, rgb(0xeceae3), 19, t, 2, 12);
                px(g, sh, 18, t, 1, 12);
            }
        }
    }

    private void arms(int dir) {
        if (dir == 1) {
            int a = step == 0 ? 0 : step == 1 ? -2 : 2;
            layer(H);
            px(g, k.cloth(), 14 + a, 43 + bob, 4, 8);
            px(g, k.skin(), 14 + a, 51 + bob, 3, 2);
            done();
            return;
        }
        int bw = halfBody();
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? 16 - bw - 3 : 16 + bw;
            int swing = (step == 1 && side == 0) || (step == 2 && side == 1) ? -1 : 0;
            layer(H);
            px(g, side == 0 ? k.cloth() : k.clothShadow(), x, 43 + bob + swing, 3, 8);
            px(g, k.skin(), x, 51 + bob + swing, 3, 2);
            done();
        }
    }

    // ---------------------------------------------------------------- head (32 x 34)
    private BufferedImage head(int dir) {
        out = image(W, HEAD_H);
        int w = k.broad() ? 11 : 10;
        if (dir != 1) {
            for (int side = -1; side <= 1; side += 2) {
                layer(HEAD_H);
                px(g, side < 0 ? k.skin() : k.skinShadow(), side < 0 ? 16 - w - 2 : 16 + w, 19, 2, s.bigEars() ? 6 : 5);
                done();
            }
        }
        layer(HEAD_H);
        Shape face = dir == 1 ? smooth(14, 7, 22, 9, 25, 15, 25, 19, 26.5, 22.5, 25, 24, 24, 29, 19, 31.5, 12, 30, 7, 24, 6, 16, 8, 9)
                : k.broad() ? smooth(16, 6, 24, 8, 27, 15, 27, 24, 23, 30, 16, 31.5, 9, 30, 5, 24, 5, 15, 8, 8)
                : smooth(16, 6, 23, 8, 26, 15, 26, 23, 22, 29, 16, 32, 10, 29, 6, 23, 6, 15, 9, 8);
        cel(g, face, k.skin(), k.skinShadow(), null, 3, 1);
        Shape old = g.getClip();
        g.clip(face);
        if (dir == 0) {
            faceFront();
        } else if (dir == 1) {
            faceSide();
        } else {
            double thin = s.hairStyle() == HairStyle.QUIFF ? .22 : .12;
            fill(g, new Rectangle(0, 0, W, s.hairStyle() == HairStyle.WAVY_MOP ? 29 : 28), mix(k.hair(), k.skin(), thin));
            speckle(g, new Rectangle(0, 8, W, 21), k.hairShadow(), 3, 0);
        }
        g.setClip(old);
        done();
        if (dir == 1) {
            layer(HEAD_H);
            fill(g, new Ellipse2D.Double(11, 18, 5, s.bigEars() ? 7 : 6), k.skin());
            px(g, k.skinShadow(), 13, 20, 1, 3);
            done();
        }
        layer(HEAD_H);
        hair(dir);
        done();
        return out;
    }

    private void faceFront() {
        Color b = k.beard(), sh = k.skinShadow();
        switch (s.beardStyle()) {
            case NONE -> { }
            case LIGHT_STUBBLE -> {
                fill(g, poly(4, 22, 9, 26, 23, 26, 28, 22, 28, 34, 4, 34), alpha(mix(b, sh, .25), 70));
                speckle(g, poly(6, 25, 26, 25, 23, 32, 9, 32), b, 4, 0);
            }
            case WISPY -> {
                speckle(g, poly(11, 25, 21, 25, 21, 26, 11, 26), b, 2, 0);
                px(g, b, 14, 30, 4, 1);
                speckle(g, poly(11, 29, 21, 29, 19, 32, 13, 32), b, 3, 1);
            }
            case SHORT_FULL -> {
                fill(g, poly(5, 23, 10, 27, 22, 27, 27, 23, 27, 34, 5, 34), alpha(b, 60));
                px(g, mix(b, k.skin(), .3), 12, 25, 8, 1);
                px(g, b, 14, 30, 4, 1);
            }
            case CLEAN_FULL -> {
                fill(g, poly(4, 19, 7, 19, 9, 25, 12, 26, 16, 25, 20, 26, 23, 25, 25, 19, 28, 19, 28, 34, 4, 34), b);
                px(g, k.skin(), 13, 27, 6, 2);
            }
        }
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? 9 : 19;
            if (blink) {
                px(g, INK, x, 20, 4, 1);
            } else if (s.narrowEyes()) {
                px(g, INK, x, 19, 4, 1);
                px(g, rgb(0xf3e8e0), x, 20, 4, 1);
                px(g, k.iris(), x + 1, 20, 2, 1);
            } else {
                px(g, INK, x, 18, 4, 1);
                px(g, rgb(0xfbf4ee), x, 19, 4, 3);
                px(g, k.iris(), x + 1, 19, 2, 3);
                px(g, Color.WHITE, x + 1, 19, 1, 1);
            }
            int by = s.narrowEyes() ? 16 : 15;
            px(g, k.brow(), x - 1, by, 6, 2);
            px(g, k.skin(), side == 0 ? x - 1 : x + 4, by, 1, 1);
        }
        if (s.uniBrow()) {
            px(g, mix(k.brow(), k.skin(), .3), 14, 16, 4, 1);
        }
        px(g, sh, 16, 21, 1, s.longNose() ? 4 : 3);
        px(g, sh, 15, s.longNose() ? 24 : 23, 3, 1);
        Color lip = mix(k.skin(), rgb(0xa0404a), .6);
        if (s.smile()) {
            px(g, rgb(0x6a2630), 12, 26, 8, 3);
            px(g, rgb(0xfdf8f2), 13, 26, 6, 2);
            px(g, k.skin(), 12, 28, 1, 1);
            px(g, k.skin(), 19, 28, 1, 1);
        } else if (s.smirk()) {
            px(g, lip, 13, 27, 5, 1);
            px(g, lip, 18, 26, 2, 1);
        } else {
            px(g, lip, 14, 27, 4, 1);
        }
    }

    private void faceSide() {
        Color b = k.beard();
        switch (s.beardStyle()) {
            case NONE -> { }
            case LIGHT_STUBBLE -> fill(g, poly(12, 22, 17, 27, 28, 25, 28, 34, 8, 34), alpha(mix(b, k.skinShadow(), .25), 70));
            case WISPY -> {
                px(g, b, 22, 25, 4, 1);
                px(g, b, 21, 30, 3, 1);
                speckle(g, poly(12, 24, 24, 27, 22, 31, 14, 29), b, 5, 0);
            }
            case SHORT_FULL -> fill(g, poly(12, 22, 18, 27, 28, 24, 28, 34, 10, 34), alpha(b, 65));
            case CLEAN_FULL -> {
                fill(g, poly(12, 16, 15, 16, 17, 24, 21, 26, 23, 25, 28, 25, 28, 34, 8, 34, 10, 25), b);
                px(g, k.skin(), 21, 27, 4, 1);
            }
        }
        int tall = s.narrowEyes() ? 1 : 3;
        if (blink) {
            px(g, INK, 19, 20, 4, 1);
        } else {
            px(g, INK, 19, 18, 4, 1);
            px(g, rgb(0xfbf4ee), 19, 19, 3, tall);
            px(g, k.iris(), 21, 19, 2, tall);
        }
        px(g, k.brow(), 19, s.narrowEyes() ? 16 : 15, 6, 2);
        if (s.longNose()) {
            px(g, k.skinShadow(), 25, 21, 2, 3);
        }
        px(g, mix(k.skin(), rgb(0xa0404a), .6), 22, 27, 3, 1);
    }

    private void hair(int dir) {
        HairStyle style = s.hairStyle();
        Shape t = dir == 0 ? hairFront(style) : dir == 1 ? hairSide(style) : hairBack(style);
        Color h = k.hair(), sh = k.hairShadow(), li = k.hairLight();
        cel(g, t, h, sh, null, 2, 1.5);
        g.clip(t);
        switch (style) {
            case CURLY_CLOUD -> {
                for (int y = 3; y < 22; y += 4) {
                    for (int x = 4 + (y / 4 % 2) * 3; x < 28; x += 5) {
                        px(g, x + y < 24 ? li : mix(li, h, .55), x, y, 2, 1);
                        px(g, sh, x + 1, y + 2, 2, 1);
                    }
                }
            }
            case QUIFF -> {
                line(g, li, 1, 9, 10, 12, 5, 20, 4);
                line(g, li, 1, 13, 11, 18, 7, 25, 8);
                line(g, mix(li, h, .5), 1, 10, 12, 14, 8, 20, 8);
            }
            case WAVY_MOP -> {
                line(g, li, 1, 7, 10, 10, 5, 15, 7);
                line(g, li, 1, 15, 6, 20, 3, 24, 9);
                line(g, li, 1, 10, 13, 13, 9, 18, 9);
                line(g, mix(li, h, .5), 1, 20, 10, 23, 9, 26, 13);
            }
            case TEXTURED_FORWARD -> {
                for (int[] p : new int[][] {{9, 8}, {14, 6}, {19, 6}, {12, 10}, {22, 8}, {17, 9}, {7, 12}}) {
                    line(g, li, 1, p[0] + 2, p[1] - 1, p[0], p[1] + 2);
                }
                if (dir == 2) {
                    for (int[] p : new int[][] {{9, 15}, {15, 13}, {21, 15}, {12, 19}, {19, 19}}) {
                        line(g, li, 1, p[0] + 2, p[1] - 1, p[0], p[1] + 2);
                    }
                }
            }
        }
    }

    /** Draws the sides of the cut seen from the front and returns the shape of the top. */
    private Shape hairFront(HairStyle style) {
        Color h = k.hair(), sh = k.hairShadow(), skin = k.skin();
        Color left = style == HairStyle.QUIFF ? sh : style == HairStyle.CURLY_CLOUD ? mix(h, skin, .25) : h;
        Color right = style == HairStyle.CURLY_CLOUD ? mix(sh, skin, .2) : sh;
        fill(g, poly(5, 19, 4, 11, 9, 9, 8, 13, 7, 19), left);
        fill(g, poly(27, 19, 28, 11, 23, 9, 24, 13, 25, 19), right);
        return switch (style) {
            case QUIFF -> smooth(5, 14, 5, 14, 7, 7, 13, 3, 21, 2, 26, 5, 28, 10, 27, 15, 27, 15, 23, 11, 16, 12, 11, 12, 9, 10, 9, 10, 7, 13);
            case WAVY_MOP -> poly(5, 15, 4, 9, 7, 5, 12, 4, 15, 2, 20, 3, 25, 5, 28, 9, 27, 15, 23, 12, 21, 14, 19, 11, 15, 13, 13, 13, 11, 16, 10, 13, 8, 15, 7, 12);
            case CURLY_CLOUD -> curls(new Rectangle2D.Double(6, 5, 20, 6), new int[][] {{6, 13, 3}, {6, 8, 4}, {10, 5, 4}, {15, 3, 4},
                    {20, 4, 4}, {25, 7, 4}, {26, 12, 3}, {10, 11, 2}, {14, 11, 2}, {18, 11, 2}, {22, 11, 2}});
            case TEXTURED_FORWARD -> smooth(5, 15, 5, 15, 5, 9, 9, 5, 13, 5, 18, 3, 23, 4, 26, 8, 27, 15, 27, 15, 24, 11, 20, 12, 17, 11, 13, 13, 10, 11, 7, 13);
        };
    }

    private static Shape hairSide(HairStyle style) {
        return switch (style) {
            case QUIFF -> poly(8, 22, 5, 17, 5, 10, 10, 5, 17, 3, 23, 1, 27, 4, 28, 9, 25, 12, 23, 10, 17, 11, 15, 14, 15, 19, 12, 19, 11, 23);
            case WAVY_MOP -> poly(8, 24, 4, 18, 4, 10, 8, 5, 14, 3, 20, 2, 26, 6, 28, 11, 26, 15, 24, 12, 22, 14, 20, 11, 16, 13, 15, 19, 12, 18, 11, 24);
            case CURLY_CLOUD -> curls(poly(7, 21, 5, 14, 8, 7, 22, 7, 25, 12, 16, 13, 15, 19, 11, 20), new int[][] {{7, 17, 3}, {7, 11, 4},
                    {11, 6, 4}, {17, 4, 4}, {22, 6, 4}, {24, 10, 3}, {20, 10, 3}, {14, 10, 3}});
            case TEXTURED_FORWARD -> poly(8, 23, 5, 17, 5, 10, 8, 8, 8, 6, 12, 6, 13, 4, 17, 5, 20, 3, 22, 5, 26, 6, 25, 8, 27, 12, 24, 12, 22, 11, 19, 12, 16, 11, 15, 16, 12, 18, 11, 23);
        };
    }

    private static Shape hairBack(HairStyle style) {
        return switch (style) {
            case CURLY_CLOUD -> curls(new Rectangle2D.Double(6, 6, 20, 13), new int[][] {{7, 18, 3}, {6, 13, 4}, {6, 8, 4}, {10, 5, 4},
                    {15, 3, 4}, {20, 4, 4}, {25, 7, 4}, {26, 13, 4}, {25, 18, 3}, {9, 22, 3}, {13, 24, 3}, {18, 24, 3}, {23, 22, 3}});
            case QUIFF -> smooth(7, 25, 4, 15, 7, 7, 13, 3, 21, 2, 26, 6, 28, 15, 25, 25, 20, 27, 16, 28, 12, 27);
            case WAVY_MOP -> poly(7, 27, 4, 19, 4, 9, 8, 5, 15, 2, 21, 3, 26, 6, 28, 10, 28, 19, 25, 27, 22, 25, 19, 28, 16, 26, 12, 28, 10, 25);
            case TEXTURED_FORWARD -> poly(7, 26, 4, 16, 5, 8, 8, 7, 8, 5, 12, 5, 13, 3, 17, 4, 19, 2, 21, 4, 25, 5, 25, 7, 28, 10, 28, 17, 25, 26, 21, 25, 18, 28, 14, 25, 11, 27);
        };
    }

    private static Area curls(Shape base, int[][] circles) {
        Area a = new Area(base);
        for (int[] c : circles) {
            a.add(new Area(new Ellipse2D.Double(c[0] - c[2], c[1] - c[2], c[2] * 2, c[2] * 2)));
        }
        return a;
    }
}
