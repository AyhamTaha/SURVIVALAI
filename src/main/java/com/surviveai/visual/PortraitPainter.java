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
import com.surviveai.character.OutfitType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/**
 * The head-and-shoulders portrait of a hero, drawn as game art by code (no photo pixels): cel shaded layers with a
 * dark outline. Which person it resembles comes only from the spec data. Pure Java (java.awt offscreen), no JavaFX.
 */
public final class PortraitPainter {

    public static final int W = 88;
    public static final int H = 92;
    private static final double CX = 44;
    private static final double CHIN = 68;

    private final HeroLook k;
    private final CharacterSpec s;
    private final BufferedImage out = image(W, H);
    private BufferedImage layer;
    private Graphics2D g;

    private PortraitPainter(HeroLook look) {
        this.k = look;
        this.s = look.spec();
    }

    public static Sprite paint(CharacterSpec spec, int outfitIndex) {
        PortraitPainter p = new PortraitPainter(HeroLook.of(spec, outfitIndex));
        p.paintAll();
        return Brush.sprite(p.out, W / 2, H - 1);
    }

    private void layer() {
        layer = image(W, H);
        g = graphics(layer);
    }

    private void done() {
        g.dispose();
        put(out, layer);
    }

    private void paintAll() {
        double w = k.faceHalf(), nk = k.neckHalf();
        layer();
        body();
        done();
        layer();
        cel(g, poly(CX - nk, 58, CX + nk, 58, CX + nk + 1, 76, CX, 80, CX - nk - 1, 76), k.skin(), k.skinShadow(), null, 5, 0);
        fill(g, poly(CX - nk, 60, CX + nk, 60, CX + nk, 69, CX, 73, CX - nk, 69), k.skinShadow());
        done();
        collar(nk);
        double ew = s.bigEars() ? 6 : 5, eh = s.bigEars() ? 13 : 11;
        for (int side = -1; side <= 1; side += 2) {
            layer();
            cel(g, new Ellipse2D.Double(CX + side * (w + 1.2) - ew / 2, 40, ew, eh), k.skin(), k.skinShadow(), null, side, 1);
            line(g, k.skinShadow(), 1, CX + side * (w + 1.5), 43, CX + side * (w + 2), 46, CX + side * (w + .5), 48);
            done();
        }
        layer();
        face(w);
        done();
        layer();
        hair(w);
        done();
    }

    private void face(double w) {
        double jw = k.jawHalf();
        Shape face = smooth(CX, 15, CX + w * .75, 19, CX + w, 31, CX + w, 46, CX + w - 1.5, 54, CX + jw + 2, CHIN - 6, CX + jw * .6, CHIN - .5,
                CX, CHIN + .5, CX - jw * .6, CHIN - .5, CX - jw - 2, CHIN - 6, CX - w + 1.5, 54, CX - w, 46, CX - w, 31, CX - w * .75, 19);
        cel(g, face, k.skin(), k.skinShadow(), null, 4.5, 1.5);
        Shape old = g.getClip();
        g.clip(face);
        fill(g, new Ellipse2D.Double(CX - 13, 33, 9, 4), k.skinLight());
        g.setColor(new Color(225, 110, 100, 48));
        g.fillOval((int) CX - 15, 50, 8, 4);
        g.fillOval((int) CX + 7, 50, 8, 4);
        beard(w, jw);
        g.setClip(old);
        eyes();
        brows();
        nose();
        mouth();
    }

    private void body() {
        double sh = k.shoulderHalf();
        Color shade = k.clothShadow(), li = k.clothLight();
        Shape torso = smooth(CX - 12, 70, CX + 12, 70, CX + sh - 8, 76, CX + sh, 85, CX + sh + 1, 100, CX + sh + 1, 100,
                CX - sh - 1, 100, CX - sh - 1, 100, CX - sh, 85, CX - sh + 8, 76);
        cel(g, torso, k.cloth(), shade, li, 6, 1);
        line(g, shade, 1.5, CX - sh + 13, 84, CX - sh + 11, 92);
        line(g, shade, 1.5, CX + sh - 13, 84, CX + sh - 11, 92);
        switch (k.outfit()) {
            case SUIT -> {
                fill(g, poly(33, 69, 55, 69, 44, 92), rgb(0xf6f1ee));
                fill(g, poly(47, 70, 55, 69, 44, 92), rgb(0xd3ccd2));
                cel(g, poly(41, 74, 47, 74, 49, 79, 46, 81, 49, 92, 39, 92, 42, 81, 39, 79), rgb(0xb3202c), rgb(0x75121d), null, 2, 0);
                speckle(g, poly(40, 82, 49, 82, 49, 92, 39, 92), rgb(0xe0505a), 9, 1);
                fill(g, poly(33, 69, 27, 74, 31, 79, 28, 81, 43, 94), shade);
                fill(g, poly(55, 69, 61, 74, 57, 79, 60, 81, 45, 94), shade);
                line(g, li, 1, 33, 69, 27, 74, 31, 79, 28, 81, 43, 94);
                line(g, li, 1, 55, 69, 61, 74, 57, 79, 60, 81, 45, 94);
            }
            case TURTLENECK -> {
                for (int x = 20; x < 70; x += 5) {
                    line(g, mix(k.cloth(), shade, .7), 1, x, 82, x, 92);
                }
            }
            case HOODIE_CREAM, HOODIE_BLACK -> {
                line(g, shade, 1, 26, 76, 35, 84, 44, 86);
                line(g, shade, 1, 62, 76, 53, 84, 44, 86);
            }
            case LINEN_SHIRT -> {
                line(g, shade, 1, 44, 80, 44, 92);
                for (int y = 83; y < 92; y += 6) {
                    px(g, rgb(0x7d6656), 45, y, 2, 2);
                }
                speckle(g, torso, mix(k.cloth(), shade, .6), 11, 3);
            }
            case WAFFLE_TEE -> {
                Shape old = g.getClip();
                g.clip(torso);
                for (int y = 74; y < 92; y += 3) {
                    px(g, li, 0, y, W, 1);
                }
                for (int y = 75; y < 92; y += 6) {
                    for (int x = 2; x < W; x += 6) {
                        px(g, shade, x, y, 1, 2);
                    }
                }
                line(g, rgb(0x15151a), 3.5, 64, 70, 40, 94);
                g.setClip(old);
            }
            case ZIP_JACKET -> {
                fill(g, poly(36, 69, 52, 69, 49, 92, 39, 92), rgb(0xeceae3));
                line(g, shade, 1.5, 36, 69, 39, 92);
                line(g, shade, 1.5, 52, 69, 49, 92);
                for (int y = 72; y < 92; y += 3) {
                    px(g, rgb(0xb8bcc6), 37 + (y - 69) / 9, y, 1, 1);
                }
                line(g, li, 1, 24, 80, 30, 92);
            }
        }
    }

    private void collar(double nk) {
        Color li = k.clothLight(), shade = k.clothShadow();
        switch (k.outfit()) {
            case SUIT -> {
                layer();
                fill(g, poly(CX - nk - 1, 66, 43, 74, 36, 78), Color.WHITE);
                done();
                layer();
                fill(g, poly(CX + nk + 1, 66, 45, 74, 52, 78), rgb(0xe2dce0));
                done();
            }
            case TURTLENECK -> {
                layer();
                cel(g, smooth(CX - nk - 2, 63, CX, 69, CX + nk + 2, 63, CX + nk + 3, 72, CX, 78, CX - nk - 3, 72), mix(k.cloth(), li, .3), shade, null, 4, 1);
                for (int x = 36; x <= 52; x += 3) {
                    line(g, mix(k.cloth(), shade, .8), 1, x, 69, x, 75);
                }
                done();
            }
            case HOODIE_CREAM, HOODIE_BLACK -> {
                layer();
                cel(g, poly(CX - nk - 4, 65, CX - nk, 68, 43, 81, CX - nk - 5, 79, CX - nk - 14, 73, CX - nk - 10, 67), mix(k.cloth(), li, .35), shade, li, 3, 2);
                cel(g, poly(CX + nk + 4, 65, CX + nk, 68, 45, 81, CX + nk + 5, 79, CX + nk + 14, 73, CX + nk + 10, 67), mix(k.cloth(), shade, .35), shade, null, 3, 2);
                done();
                Color cord = rgb(k.outfit() == OutfitType.HOODIE_CREAM ? 0x9c8f72 : 0xb4b4c0);
                Graphics2D q = graphics(out);
                line(q, cord, 1.6, 39, 80, 38, 91);
                line(q, cord, 1.6, 49, 80, 50, 91);
                px(q, mix(cord, INK, .3), 37, 90, 3, 2);
                px(q, mix(cord, INK, .3), 49, 90, 3, 2);
                q.dispose();
            }
            case LINEN_SHIRT -> {
                layer();
                fill(g, poly(CX - nk - 3, 65, 43, 75, 34, 80, CX - nk - 6, 71), li);
                fill(g, poly(CX + nk + 3, 65, 45, 75, 54, 80, CX + nk + 6, 71), mix(k.cloth(), shade, .35));
                done();
                Graphics2D q = graphics(out);
                line(q, rgb(0xc9ccd6), 1, 38, 70, 41, 77, 44, 81);
                line(q, rgb(0xc9ccd6), 1, 50, 70, 47, 77, 44, 81);
                px(q, rgb(0xeef0f6), 43, 81, 2, 3);
                q.dispose();
            }
            case WAFFLE_TEE -> {
                Graphics2D q = graphics(out);
                line(q, shade, 2.5, CX - nk - 1, 69, CX, 78, CX + nk + 1, 69);
                q.dispose();
            }
            case ZIP_JACKET -> {
                layer();
                fill(g, poly(CX - nk - 2, 63, CX - nk + 3, 70, 38, 78, CX - nk - 6, 72), li);
                fill(g, poly(CX + nk + 2, 63, CX + nk - 3, 70, 50, 78, CX + nk + 6, 72), k.cloth());
                done();
            }
        }
    }

    private void eyes() {
        Color h = k.skinShadow(), iris = k.iris();
        int y = 43;
        for (int side = -1; side <= 1; side += 2) {
            int x = side < 0 ? (int) CX - 13 : (int) CX + 5;
            if (s.narrowEyes()) {
                px(g, rgb(0xf3e8e0), x + 1, y + 1, 6, 2);
                px(g, iris, x + 3, y + 1, 3, 2);
                px(g, INK, x + 4, y + 1, 1, 2);
                px(g, Color.WHITE, x + 3, y + 1, 1, 1);
                line(g, INK, 1, x, y + 1, x + 4, y - .5, x + 8, y + 1);
                px(g, h, x + 1, y + 3, 6, 1);
                px(g, h, x + 1, y - 2, 6, 1);
            } else {
                int tall = s.uniBrow() ? 5 : 4;
                px(g, rgb(0xfbf4ee), x + 1, y, 6, tall);
                px(g, iris, x + 2, y, 4, tall);
                px(g, mix(iris, Color.WHITE, .25), x + 3, y + tall - 2, 2, 1);
                px(g, INK, x + 3, y + 1, 2, 2);
                px(g, Color.WHITE, x + 2, y + 1, 1, 1);
                px(g, INK, x + 1, y - 1, 6, 1);
                px(g, INK, side < 0 ? x : x + 7, y, 1, 1);
                px(g, h, x + 2, y + tall, 4, 1);
                if (s.straightBrows()) {
                    px(g, mix(k.skin(), h, .7), x + 1, y - 2, 6, 1);
                }
            }
        }
    }

    private void brows() {
        Color b = k.brow();
        double c = CX;
        if (s.uniBrow()) {
            fill(g, poly(c - 15, 40, c - 11, 36.5, c - 2, 38.5, c - 2, 41.5, c - 10, 40), b);
            fill(g, poly(c + 2, 38.5, c + 11, 36.5, c + 15, 40, c + 10, 40, c + 2, 41.5), b);
            px(g, mix(b, k.skin(), .35), c - 2, 39, 4, 2);
        } else if (s.smirk()) {
            fill(g, poly(c - 15, 40, c - 10, 36, c - 3, 38, c - 3, 40.5, c - 10, 39), b);
            fill(g, poly(c + 3, 38, c + 10, 35.5, c + 15, 39, c + 10, 38.5, c + 3, 40.5), b);
        } else if (s.straightBrows()) {
            fill(g, poly(c - 15, 39.5, c - 12, 36.5, c - 3, 37.5, c - 3, 41, c - 10, 40), b);
            fill(g, poly(c + 3, 37.5, c + 12, 36.5, c + 15, 39.5, c + 10, 40, c + 3, 41), b);
        } else {
            fill(g, poly(c - 15, 40, c - 12, 37.5, c - 4, 38.5, c - 4, 41, c - 12, 40.5), b);
            fill(g, poly(c + 4, 38.5, c + 11, 36.5, c + 15, 39, c + 11, 39.5, c + 4, 41), b);
        }
    }

    private void nose() {
        Color sh = k.skinShadow(), li = k.skinLight();
        if (s.longNose()) {
            line(g, sh, 1.7, CX + 1.5, 42, CX + 2.3, 50, CX + 4.5, 56);
            line(g, li, 1.5, CX, 45, CX, 52);
            fill(g, poly(CX - 4, 55.5, CX + 5, 55.5, CX + .5, 60), sh);
            px(g, mix(sh, INK, .5), CX - 3, 55, 2, 1);
            px(g, mix(sh, INK, .5), CX + 3, 55, 2, 1);
            return;
        }
        line(g, sh, 1.3, CX + 2, 46, CX + 3, 52);
        fill(g, poly(CX - 3, 54, CX + 4, 54, CX + 1, 56.5), sh);
        px(g, mix(sh, INK, .45), CX - 3, 54, 1, 1);
        px(g, mix(sh, INK, .45), CX + 3, 54, 1, 1);
        px(g, li, CX - 1, 51, 2, 2);
    }

    private void mouth() {
        Color lip = mix(k.skin(), rgb(0xb04a52), .55);
        if (s.smile()) {
            Shape m = smooth(CX - 8, 59, CX - 8, 59, CX, 60, CX + 8, 58.5, CX + 8, 58.5, CX + 4, 63, CX, 64, CX - 4, 63);
            fill(g, m, rgb(0x6a2630));
            Shape old = g.getClip();
            g.clip(m);
            px(g, rgb(0xfdf8f2), CX - 8, 58, 17, 4);
            g.setClip(old);
            line(g, mix(lip, INK, .35), 1, CX - 8, 59, CX, 60.3, CX + 8, 58.5);
            line(g, lip, 1.3, CX - 4, 64, CX, 65, CX + 4, 64);
        } else if (s.smirk()) {
            line(g, mix(lip, INK, .45), 1.2, CX - 6, 62, CX + 1, 63, CX + 7, 59.5);
            line(g, lip, 1.6, CX - 3, 64, CX + 1, 64.5, CX + 4, 63);
            px(g, k.skinShadow(), CX + 8, 58, 1, 3);
        } else {
            line(g, mix(lip, INK, .4), 1, CX - 5, 61, CX, 61.8, CX + 5, 60.6);
            line(g, lip, 2, CX - 3, 63, CX, 63.5, CX + 3, 63);
        }
    }

    private void beard(double w, double jw) {
        Color b = k.beard();
        double c = CX;
        switch (s.beardStyle()) {
            case NONE -> { }
            case LIGHT_STUBBLE -> {
                Area a = new Area(smooth(c - w - 2, 45, c - w + 4, 55, c - 9, 57, c, 56, c + 9, 57, c + w - 4, 55, c + w + 2, 45,
                        c + w + 2, 72, c + w + 2, 72, c - w - 2, 72, c - w - 2, 72));
                a.subtract(new Area(new Ellipse2D.Double(c - 10, 57, 20, 10)));
                fill(g, a, alpha(mix(b, k.skinShadow(), .25), 58));
                speckle(g, a, b, 5, 2);
            }
            case WISPY -> {
                speckle(g, poly(c - 8, 57, c + 8, 57, c + 9, 60, c + 3, 59, c - 3, 59, c - 9, 60), b, 2, 0);
                line(g, mix(b, k.skin(), .25), 1, c - 8, 59.5, c, 57.5, c + 8, 59.5);
                speckle(g, smooth(c - 6, 65.5, c, 66, c + 6, 65.5, c + 5, 70, c - 5, 70), b, 2, 1);
                for (int side = -1; side <= 1; side += 2) {
                    speckle(g, poly(c + side * (w - 2), 50, c + side * (w + 1), 50, c + side * (jw + 2), 70, c + side * 3, 70, c + side * jw, 64), b, 4, 4);
                }
            }
            case SHORT_FULL -> {
                Area a = new Area(smooth(c - w - 2, 47, c - w + 4, 57, c - 8, 58, c, 57, c + 8, 58, c + w - 4, 57, c + w + 2, 47,
                        c + w, 72, c + w, 72, c - w, 72, c - w, 72));
                a.subtract(new Area(new Ellipse2D.Double(c - 8, 58, 17, 9)));
                fill(g, a, alpha(b, 52));
                speckle(g, a, b, 5, 3);
                line(g, mix(b, k.skin(), .3), 1.2, c - 7, 60.5, c, 58, c + 7, 59);
                speckle(g, poly(c - 4, 66, c + 4, 66, c + 3, 70, c - 3, 70), b, 2, 0);
            }
            case CLEAN_FULL -> {
                Area a = new Area(poly(c - w - 2, 40, c - w + 2, 41, c - w + 3, 53, c - 13, 60, c - 8, 58, c - 3, 56.8, c, 57.8, c + 3, 56.8,
                        c + 8, 58, c + 13, 60, c + w - 3, 53, c + w - 2, 41, c + w + 2, 40, c + w + 2, 74, c - w - 2, 74));
                a.subtract(new Area(smooth(c - 7, 60.5, c, 59.8, c + 7, 60.2, c + 4, 65, c, 65.5, c - 4, 65)));
                fill(g, a, b);
                speckle(g, a, k.hairLight(), 9, 5);
                speckle(g, a, k.hairShadow(), 4, 1);
                speckle(g, poly(c - w, 40, c - w + 5, 43, c - w + 7, 53, c - w + 2, 52), k.skinShadow(), 3, 0);
                fill(g, poly(c - 1, 66, c + 1, 66, c, 68), b);
            }
        }
    }

    /** Faded sides, shared by every cut: darker at the top, melting into the skin toward the ear. */
    private void fade(double w) {
        Color h = k.hair(), skin = k.skin();
        for (int side = -1; side <= 1; side += 2) {
            Shape a = smooth(CX + side * (w - 5), 20, CX + side * (w - 5), 20, CX + side * (w + .3), 24, CX + side * (w + .6), 34,
                    CX + side * w, 43, CX + side * w, 43, CX + side * (w - 1.8), 39, CX + side * (w - 2.6), 30, CX + side * (w - 6), 25);
            Shape old = g.getClip();
            g.clip(a);
            px(g, mix(h, skin, .08), 0, 0, W, 29);
            px(g, mix(h, skin, .25), 0, 29, W, 6);
            px(g, mix(h, skin, .45), 0, 35, W, 10);
            speckle(g, a, mix(k.hairShadow(), skin, .15), 4, 1);
            g.setClip(old);
        }
    }

    private void hair(double w) {
        Color b = k.hair(), sh = k.hairShadow(), li = k.hairLight();
        double c = CX;
        fade(w);
        switch (s.hairStyle()) {
            case QUIFF -> {
                Shape top = smooth(c - w, 29, c - w, 29, c - w + 1, 18, c - 11, 10, c + 2, 7, c + 13, 6.5, c + 19, 12, c + w + 1, 22,
                        c + w - 1, 30, c + w - 1, 30, c + 13, 22.5, c + 2, 23.5, c - 9, 24, c - 13, 22, c - 13, 22, c - 15, 26);
                cel(g, top, b, sh, null, 3, 2);
                g.clip(top);
                for (int i = 0; i < 6; i++) {
                    line(g, i % 2 == 0 ? li : mix(li, b, .5), i % 2 == 0 ? 1.5 : 1, c - 12 + i * 2.5, 23 - i * .3, c - 8 + i * 4, 10 + i,
                            c + 4 + i * 3.6, 9 + i * 2.3);
                }
                line(g, sh, 1.5, c - 12, 23, c - 14, 16, c - 9, 11);
            }
            case WAVY_MOP -> {
                Shape top = smooth(c - w + .5, 31, c - w - 1.5, 22, c - 16, 13, c - 7, 8, c + 1, 6.5, c + 10, 7.5, c + 16, 13, c + w + 1.5, 22,
                        c + w - .5, 31, c + w - .5, 31, c + 13, 23, c + 8, 26, c + 4, 22, c + 4, 22, c - 1, 25.5, c - 6, 25, c - 9, 30, c - 9, 30,
                        c - 11, 25, c - 15, 29, c - 15, 29, c - 16, 25);
                cel(g, top, b, sh, null, 3.5, 2);
                g.clip(top);
                for (int i = 0; i < 5; i++) {
                    line(g, li, 1.6, c - 15 + i * 7, 16 + (i % 2) * 2, c - 8 + i * 7, 8 + (i % 3), c - 1 + i * 6, 17 + (i % 2) * 3);
                    line(g, sh, 1.2, c - 12 + i * 7, 21, c - 8 + i * 6, 15, c - 3 + i * 7, 23);
                }
                line(g, li, 1.2, c - 10, 29, c - 9, 22, c - 3, 19);
            }
            case CURLY_CLOUD -> {
                Area top = new Area(smooth(c - w - 1, 30, c - w - 2, 17, c - 10, 8, c + 6, 6, c + 17, 11, c + w + 2, 20, c + w + 1, 30,
                        c + 10, 24, c, 25.5, c - 10, 24));
                double[][] curls = {{-19, 27, 3.6}, {-19.5, 20, 4.5}, {-16, 13, 5}, {-9.5, 8, 5}, {-2, 6, 5.2}, {6, 5.5, 5}, {13, 8, 5.2},
                        {18, 14, 4.8}, {19.5, 21, 4}, {18.5, 28, 3.2}, {-14, 24, 3.2}, {-8, 24.5, 3}, {-2, 25, 3}, {4, 24, 3.2}, {10, 24.5, 3}, {15, 24, 3}};
                for (double[] u : curls) {
                    top.add(new Area(new Ellipse2D.Double(c + u[0] - u[2], u[1] - u[2], u[2] * 2, u[2] * 2)));
                }
                cel(g, top, b, sh, null, 3, 2);
                g.clip(top);
                int n = 0;
                for (int y = 6; y < 28; y += 4) {
                    for (int x = -22 + ((y / 4) % 2) * 3; x < 22; x += 6) {
                        n++;
                        int xx = (int) c + x + (n * 5 % 3) - 1, yy = y + (n * 7 % 3) - 1;
                        px(g, sh, xx, yy + 2, 3, 1);
                        px(g, sh, xx + 3, yy, 1, 2);
                        if (x + y < 18) {
                            px(g, li, xx, yy, 2, 1);
                            px(g, li, xx - 1, yy + 1, 1, 1);
                        } else {
                            px(g, mix(li, b, .55), xx, yy, 2, 1);
                        }
                    }
                }
            }
            case TEXTURED_FORWARD -> {
                Shape top = smooth(c - w + .5, 31, c - w + .5, 31, c - w - 1, 22, c - 15, 16, c - 10, 13, c - 4, 11, c + 1, 8, c + 8, 7.5,
                        c + 12, 10, c + 16, 12, c + w + .5, 21, c + w - .5, 31, c + w - .5, 31, c + 14, 24, c + 9, 22.5, c + 5, 24, c + 1, 22,
                        c - 3, 24.5, c - 7, 23, c - 11, 25.5, c - 14, 24);
                cel(g, top, b, sh, null, 3, 2);
                g.clip(top);
                for (int i = 0; i < 5; i++) {
                    line(g, li, 1.3, c - 16 + i * 7, 18 + (i % 2) * 2, c - 12 + i * 7, 11 + (i % 3), c - 7 + i * 6, 15 + (i % 2) * 2);
                    line(g, sh, 1.3, c - 13 + i * 7, 23, c - 12 + i * 6, 18, c - 7 + i * 6, 20);
                }
            }
        }
    }
}
