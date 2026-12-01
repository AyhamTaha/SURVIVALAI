package com.surviveai.visual;

import com.surviveai.character.BeardStyle;
import com.surviveai.character.CharacterSpec;
import com.surviveai.character.HairStyle;
import com.surviveai.character.OutfitType;
import com.surviveai.model.Direction;

/**
 * Paints a character from a {@link CharacterSpec}: four directions (left is the mirror of right), a 2-frame idle
 * (breathing, with blinking handled by the caller via {@code blink}) and a 4-frame walk cycle with leg and arm swing.
 * About 3.3 heads tall, 32x55 body pixels inside a 34x62 sprite (room for the outline). Original work, pure Java,
 * deterministic. The shape comes from the code; WHO the character looks like comes only from the spec data.
 */
public final class CharacterPainter {

    public static final int W = 34;
    public static final int H = 62;
    public static final int ANCHOR_X = 17;
    public static final int ANCHOR_Y = 58;
    private static final int TX = 1;
    private static final int TY = 3;
    private static final int HY = 11;
    private static final double HRY = 8.6;

    private record Pose(int dy, int lLeg, int rLeg, int lArm, int rArm, int stride, int swing) {}

    private record Outfit(int col, int pants, int shoes, boolean shortSleeves, int cuff, OutfitType type) {}

    private final PixelCanvas cv = new PixelCanvas(W, H);
    private final CharacterSpec s;
    private final Outfit out;
    private final Pose pose;
    private final boolean blink;

    private CharacterPainter(CharacterSpec spec, OutfitType type, Pose pose, boolean blink) {
        this.s = spec;
        this.out = outfit(type);
        this.pose = pose;
        this.blink = blink;
    }

    /**
     * @param walking true for the 4-frame walk cycle (frame 0..3), false for the 2-frame idle (frame 0..1)
     * @param blink   close the eyes in this frame
     */
    public static Sprite frame(CharacterSpec spec, int outfitIndex, Direction facing, boolean walking, int frame, boolean blink) {
        Pose pose = pose(walking, frame);
        CharacterPainter p = new CharacterPainter(spec, spec.outfit(outfitIndex), pose, blink);
        switch (facing) {
            case DOWN -> p.front();
            case UP -> p.back();
            case RIGHT, LEFT -> p.side();
        }
        p.outline();
        PixelCanvas result = facing == Direction.LEFT ? p.cv.flipped() : p.cv;
        return new Sprite(W, H, ANCHOR_X, ANCHOR_Y, result.data());
    }

    private static Pose pose(boolean walking, int frame) {
        if (!walking) {
            return new Pose((frame & 1) == 1 ? -1 : 0, 0, 0, 0, 0, 0, 0);
        }
        int w = frame & 3, phase = w == 0 ? 1 : w == 2 ? -1 : 0, dy = (w & 1) == 1 ? -1 : 0;
        return new Pose(dy, phase > 0 ? 1 : phase < 0 ? -2 : 0, phase > 0 ? -2 : phase < 0 ? 1 : 0,
                phase > 0 ? 1 : phase < 0 ? -1 : 0, phase > 0 ? -1 : phase < 0 ? 1 : 0, phase * 4, phase * 3);
    }

    // ---------------------------------------------------------------- drawing helpers (logical coordinates)
    private void px(double x, double y, int c) {
        cv.px((int) Math.floor(x) + TX, (int) Math.floor(y) + TY, c);
    }

    private void rect(int x, int y, int w, int h, int c) {
        cv.rect(x + TX, y + TY, w, h, c);
    }

    private void clear(int x, int y, int w, int h) {
        cv.clearRect(x + TX, y + TY, w, h);
    }

    private void ell(double cx, double cy, double rx, double ry, int c) {
        cv.ellipse(cx + TX, cy + TY, rx, ry, c);
    }

    private void ell(double cx, double cy, double rx, double ry, int c, PixelCanvas.Mask m) {
        cv.ellipse(cx + TX, cy + TY, rx, ry, c, (x, y) -> m.test(x - TX, y - TY));
    }

    private void fill(PixelCanvas.Mask inside, int c, PixelCanvas.Mask extra) {
        for (int y = -3; y < 58; y++) {
            for (int x = 0; x < 32; x++) {
                if (inside.test(x, y) && (extra == null || extra.test(x, y))) {
                    px(x, y, c);
                }
            }
        }
    }

    private static int shade(int c, double k) {
        return Argb.shade(c, k);
    }

    private static double hh(double x, double y, double seed) {
        return Noise.hash(x, y, seed);
    }

    // ---------------------------------------------------------------- outfits
    private static Outfit outfit(OutfitType t) {
        return switch (t) {
            case SUIT -> new Outfit(Argb.hex("#1d1e25"), Argb.hex("#17181e"), Argb.hex("#0d0d11"), false, Argb.hex("#f0f0ec"), t);
            case WAFFLE_TEE -> new Outfit(Argb.hex("#e9e0c8"), Argb.hex("#2b3040"), Argb.hex("#26272d"), true, 0, t);
            case TURTLENECK -> new Outfit(Argb.hex("#eee8dc"), Argb.hex("#383d4c"), Argb.hex("#27272c"), false, Argb.hex("#d9d2c4"), t);
            case HOODIE_CREAM -> new Outfit(Argb.hex("#eadfc9"), Argb.hex("#2c2f3a"), Argb.hex("#24242a"), false, shade(Argb.hex("#eadfc9"), -.12), t);
            case HOODIE_BLACK -> new Outfit(Argb.hex("#1f1f25"), Argb.hex("#2c2f3a"), Argb.hex("#e6e6e6"), false, shade(Argb.hex("#1f1f25"), -.2), t);
            case ZIP_JACKET -> new Outfit(Argb.hex("#26314a"), Argb.hex("#2a3144"), Argb.hex("#e8e8e8"), false, Argb.hex("#1b2338"), t);
            case LINEN_SHIRT -> new Outfit(Argb.hex("#cdbea2"), Argb.hex("#3a3c45"), Argb.hex("#4a3626"), true, 0, t);
        };
    }

    private static int c(String hex) {
        return Argb.hex(hex);
    }

    // ---------------------------------------------------------------- FRONT
    private void front() {
        legsFront();
        torsoArmsFront();
        headFront();
        hairFront();
    }

    private void legsFront() {
        int w = s.torsoWidth() > 15 ? 6 : 5, lx = s.torsoWidth() > 15 ? 9 : 11, rx = 32 - lx - w;
        leg(lx, w, pose.lLeg());
        leg(rx, w, pose.rLeg());
    }

    private void leg(int x, int w, int off) {
        rect(x, 37, w, 15 + off, out.pants());
        rect(x + w - 1, 37, 1, 15 + off, shade(out.pants(), -.22));
        rect(x + 1, 44, 1, Math.max(0, 6 + off), shade(out.pants(), .07));
        rect(x - 1, 52 + off, w + 2, 3, out.shoes());
        px(x, 52 + off, shade(out.shoes(), .35));
        rect(x - 1, 54 + off, w + 2, 1, shade(out.shoes(), -.35));
    }

    private void torsoArmsFront() {
        int wt = s.torsoWidth(), x0 = 16 - wt / 2, t = 22 + pose.dy();
        rect(14, 19 + pose.dy(), 5, 6, shade(s.skin(), -.2));
        rect(x0, t, wt, 16, out.col());
        clear(x0, t, 1, 1);
        clear(x0 + wt - 1, t, 1, 1);
        rect(x0 + wt - 2, t + 2, 2, 13, shade(out.col(), -.14));
        for (int side = -1; side <= 1; side += 2) {
            int ax = side < 0 ? x0 - 3 : x0 + wt, ao = side < 0 ? pose.lArm() : pose.rArm();
            arm(ax, t + ao, side);
        }
        frontDetail(t, x0, wt);
    }

    /** One arm hanging at x with its top at y (3 px wide). */
    private void arm(int ax, int top, int side) {
        rect(ax, top + 1, 3, 15, out.col());
        if (out.shortSleeves()) {
            rect(ax, top + 6, 3, 10, s.skin());
            rect(ax + (side < 0 ? 0 : 2), top + 6, 1, 10, shade(s.skin(), -.18));
            rect(ax, top + 5, 3, 1, shade(out.col(), -.18));
        } else {
            rect(ax + (side < 0 ? 0 : 2), top + 2, 1, 13, shade(out.col(), -.16));
            rect(ax, top + 14, 3, 1, out.cuff() != 0 ? out.cuff() : shade(out.col(), -.2));
        }
        rect(ax, top + 16, 3, 3, s.skin());
        rect(ax + (side < 0 ? 0 : 2), top + 16, 1, 3, shade(s.skin(), -.18));
        clear(ax + (side < 0 ? 0 : 2), top + 18, 1, 1);
    }

    private void frontDetail(int t, int x0, int wt) {
        switch (out.type()) {
            case SUIT -> {
                for (int i = 0; i < 9; i++) { int w = 3 - i / 3; rect(16 - w, t + i, w * 2, 1, c("#f1f1ee")); }
                rect(15, t + 1, 2, 11, c("#b3232b")); rect(15, t + 1, 2, 2, c("#7d1820")); px(15, t + 5, c("#d8565d")); px(16, t + 8, c("#d8565d"));
                for (int i = 0; i < 10; i++) { px(13 - i / 3, t + i, c("#30323f")); px(18 + i / 3, t + i, c("#30323f")); }
                px(21, t + 6, c("#f1f1ee")); px(22, t + 6, c("#f1f1ee")); px(16, t + 14, c("#3b3d4a"));
            }
            case WAFFLE_TEE -> {
                for (int y = t + 2; y < t + 16; y += 2) rect(x0 + 1, y, wt - 2, 1, c("#f5eedb"));
                for (int y = t + 3; y < t + 16; y += 4) for (int x = x0 + 1; x < x0 + wt - 1; x += 4) px(x, y, c("#d4cbb2"));
                int[][] leaf = {{21, 9}, {22, 10}, {22, 11}, {21, 12}, {20, 13}, {19, 14}, {18, 15}, {20, 8}, {21, 7}, {17, 12}, {16, 13}, {15, 14}, {23, 12}};
                for (int[] p : leaf) px(p[0], t + p[1], c("#4a4d55"));
                for (int i = 0; i < 14; i++) { px(x0 + wt - 4 - i, t + i, c("#15151a")); px(x0 + wt - 3 - i, t + i, c("#15151a")); }
                rect(14, t, 4, 1, shade(s.skin(), -.15));
            }
            case TURTLENECK -> {
                for (int x = x0 + 1; x < x0 + wt - 1; x += 2) rect(x, t + 3, 1, 12, c("#d9d2c4"));
                rect(12, t - 3, 9, 5, c("#eee8dc")); for (int x = 12; x < 21; x += 2) rect(x, t - 3, 1, 5, c("#d9d2c4"));
                rect(12, t + 1, 9, 1, c("#d9d2c4"));
            }
            case HOODIE_CREAM, HOODIE_BLACK -> {
                int col = out.col(), draw = out.type() == OutfitType.HOODIE_CREAM ? c("#f7f3e6") : c("#9a9aa6");
                ell(16, t + 1, 9.4, 3.3, shade(col, -.1)); ell(16, t - 1, 3.2, 1.5, shade(s.skin(), -.3));
                rect(14, t + 4, 1, 8, draw); rect(18, t + 4, 1, 8, draw); px(14, t + 12, shade(draw, -.2)); px(18, t + 12, shade(draw, -.2));
                rect(x0 + 2, t + 10, wt - 4, 4, shade(col, -.09)); px(x0 + 2, t + 10, shade(col, -.25)); px(x0 + wt - 3, t + 10, shade(col, -.25));
                for (int y = t + 4; y < t + 10; y += 2) px(x0 + 3, y, shade(col, .05));
            }
            case ZIP_JACKET -> {
                rect(13, t, 6, 15, c("#eceae3")); for (int y = t + 1; y < t + 15; y += 2) rect(13, y, 6, 1, c("#dcd9d0"));
                for (int y = t; y < t + 16; y++) { px(12, y, c("#19213a")); px(19, y, c("#19213a")); if (y % 2 == 0) px(12, y, c("#b8bcc6")); }
                rect(11, t - 1, 2, 2, c("#1b2338")); rect(19, t - 1, 2, 2, c("#1b2338")); rect(14, t, 4, 1, shade(s.skin(), -.15));
            }
            case LINEN_SHIRT -> {
                for (int y = t + 1; y < t + 16; y++) for (int x = x0 + 1; x < x0 + wt - 1; x++) if (hh(x, y, 3) > .78) px(x, y, c("#e0d3b8"));
                for (int i = 0; i < 6; i++) { int half = (6 - i) / 2; rect(16 - half - 1, t + i, half * 2 + 2, 1, shade(s.skin(), -.18)); }
                rect(12, t - 1, 3, 2, c("#e6dac0")); rect(17, t - 1, 3, 2, c("#e6dac0"));
                int[][] chain = {{15, 1}, {15, 2}, {16, 3}, {17, 2}, {17, 1}};
                for (int[] p : chain) px(p[0], t + p[1], c("#cbd0d9"));
                rect(16, t + 5, 1, 11, c("#b9aa8d")); for (int y : new int[] {7, 10, 13}) px(16, t + y, c("#7d705a"));
            }
        }
    }

    private boolean insideHeadFront(int x, int y, double cy) {
        double d = (y + .5 - cy) / HRY;
        if (d < -1 || d > 1) {
            return false;
        }
        double rxe = s.headWidth() * (1 - s.jaw() * Math.pow(Math.max(0, d), 1.6)), e = (x + .5 - 16) / rxe;
        return e * e + d * d <= 1;
    }

    private void headFront() {
        double cx = 16, cy = HY + pose.dy(), rx = s.headWidth();
        PixelCanvas.Mask inside = (x, y) -> insideHeadFront(x, y, cy);
        int ew = s.bigEars() ? 3 : 2, icy = (int) cy;
        rect((int) Math.round(cx - rx) - ew + 1, icy - 1, ew, 4, s.skin());
        rect((int) Math.round(cx + rx) - 1, icy - 1, ew, 4, s.skin());
        px(Math.round(cx - rx) - ew + 2, icy + 1, shade(s.skin(), -.25));
        px(Math.round(cx + rx), icy + 1, shade(s.skin(), -.25));
        fill(inside, s.skin(), null);
        fill(inside, shade(s.skin(), -.16), (x, y) -> (x + .5 - cx) / rx > .6 || y > cy + HRY - 2);
        fill(inside, shade(s.skin(), .07), (x, y) -> y < cy + 1 && x < cx - 1);
        // brows
        int yb = icy - 2;
        if (s.straightBrows()) {
            rect(10, yb + 1, 5, 2, s.browColor()); rect(17, yb + 1, 5, 2, s.browColor()); px(10, yb, s.browColor()); px(21, yb, s.browColor());
        } else {
            rect(10, yb, 4, 2, s.browColor()); rect(18, yb, 4, 2, s.browColor()); px(13, yb + 1, s.browColor()); px(18, yb + 1, s.browColor());
        }
        if (s.uniBrow()) {
            rect(14, yb + 1, 4, 1, s.browColor());
        }
        // eyes
        int ey = icy + 1;
        for (int ex : new int[] {11, 19}) {
            if (blink) {
                rect(ex, ey + 1, 2, 1, c("#22150f"));
            } else {
                rect(ex, ey, 2, 2, s.eye()); px(ex, ey, c("#8d6e5a"));
                px(ex - 1, ey - 1, shade(s.skin(), -.3)); px(ex + 2, ey - 1, shade(s.skin(), -.3)); px(ex + 1, ey + 2, shade(s.skin(), -.12));
            }
        }
        px(16, icy + 3, shade(s.skin(), -.25)); px(16, icy + 4, shade(s.skin(), -.3));
        px(15, icy + 5, shade(s.skin(), -.42)); px(17, icy + 5, shade(s.skin(), -.42));
        if (s.straightBrows()) { px(14, icy + 4, shade(s.skin(), -.3)); px(18, icy + 4, shade(s.skin(), -.3)); }   // broader nose tip
        int yM = icy + 6;
        beardFront(inside, icy, yM);
        int lips = c("#a15c4c");
        if (s.smile()) {
            rect(14, yM, 5, 1, c("#f6f1ea")); rect(14, yM + 1, 5, 1, shade(lips, .1)); px(13, yM, shade(s.skin(), -.25)); px(19, yM, shade(s.skin(), -.25));
        } else if (s.smirk()) {
            rect(14, yM, 5, 1, lips); px(19, yM - 1, lips); px(13, yM + 1, shade(lips, -.2));
        } else {
            rect(14, yM, 5, 1, lips);
        }
    }

    private void beardFront(PixelCanvas.Mask inside, int cy, int yM) {
        BeardStyle b = s.beardStyle();
        if (b == BeardStyle.NONE) {
            return;
        }
        if (b == BeardStyle.CLEAN_FULL) {
            for (int x = 0; x < 32; x++) {
                double adx = Math.abs(x + .5 - 16);
                int top = (int) Math.ceil(cy + 2.6 + Math.max(0, 5.9 - adx) * .46);
                for (int y = top; y <= cy + HRY; y++) {
                    if (!inside.test(x, y) || (x >= 14 && x <= 18 && y >= yM - 1 && y <= yM + 1) || (y == top && (x + y) % 2 == 0)) {
                        continue;
                    }
                    px(x, y, hh(x, y, 8) < .1 ? shade(s.beard(), .35) : s.beard());
                }
            }
            rect(13, cy + 4, 7, 2, s.beard()); px(12, cy + 5, s.beard()); px(20, cy + 5, s.beard());
            return;
        }
        double density = b == BeardStyle.SHORT_FULL ? .66 : b == BeardStyle.WISPY ? .4 : .2;
        double off = b == BeardStyle.SHORT_FULL ? 1.1 : b == BeardStyle.WISPY ? 1.6 : .6;
        boolean stubble = b == BeardStyle.LIGHT_STUBBLE;
        for (int y = cy + 1; y <= cy + HRY; y++) {
            for (int x = 0; x < 32; x++) {
                if (!inside.test(x, y)) continue;
                double adx = Math.abs(x + .5 - 16), top = cy + 5.2 - 0.25 * adx + off;
                if (y < top || (x >= 14 && x <= 18 && y >= yM - 1 && y <= yM + 1)) continue;
                if (hh(x, y, 5) < density) px(x, y, hh(x, y, 8) < .12 ? shade(s.beard(), .3) : s.beard());
                else if (density < 1 && !stubble) px(x, y, shade(s.skin(), -.1));
            }
        }
        if (b == BeardStyle.SHORT_FULL) rect(13, cy + 4, 7, 2, s.beard());
        else if (b == BeardStyle.WISPY) rect(13, cy + 5, 7, 1, shade(s.beard(), .05));
    }

    private void hairFront() {
        int dy = pose.dy();
        int hair = s.hair(), hl = s.hairHighlight();
        switch (s.hairStyle()) {
            case TEXTURED_FORWARD -> {
                ell(16, 5.6 + dy, 7.6, 4.8, hair);
                ell(16, 7.2 + dy, 7.6, 3.6, hair, (x, y) -> y <= 8 + dy);
                ell(19, 3.8 + dy, 4.4, 2.6, hair);
                rect(9, 7 + dy, 1, 5, hair); rect(22, 7 + dy, 1, 5, hair);
                rect(9, 8 + dy, 1, 3, shade(hair, .12)); rect(22, 8 + dy, 1, 3, shade(hair, .12));
                int[][] tufts = {{12, 9}, {14, 8}, {16, 9}, {18, 8}, {20, 9}};
                for (int[] t : tufts) { px(t[0], t[1] + dy - 1, hair); px(t[0], t[1] + dy - 2, hair); }
                ell(14, 3.6 + dy, 6, 2.1, hl, (x, y) -> (x * 3 + y * 5) % 7 < 3);
                for (int i = 0; i < 6; i++) px(10 + i * 2, 5 + dy + (i % 2), hl);
            }
            case WAVY_MOP -> {
                ell(16, 6 + dy, 8.2, 6.4, hair, (x, y) -> y <= 9 + dy || ((x < 9 || x > 23) && y <= 12 + dy));
                double[][] bumps = {{11.5, 2.6, 3.4}, {16, 1.4, 3.9}, {20.5, 2.6, 3.4}};
                for (double[] b : bumps) ell(b[0], b[1] + dy, b[2], b[2] * .9, hair);
                ell(16, 5 + dy, 8.2, 5.4, hl, (x, y) -> y <= 7 + dy && y >= dy && (Math.floor((x + Math.sin(y * .8) * 2.4) / 3) + Math.floor(y / 3.4)) % 2 == 0 && hh(x, y, 2) > .35);
                for (int x = 12; x <= 22; x++) {
                    int yy = 7 + dy + (int) Math.floor((x - 12) * .1);
                    px(x, yy, hair); if (x % 3 == 0) px(x, yy + 1, hair); if (x % 4 == 0) px(x, yy, hl);
                }
                rect(8, 8 + dy, 1, 4, hair); rect(23, 8 + dy, 1, 4, hair);
            }
            case CURLY_CLOUD -> {
                ell(16, 6.2 + dy, 8.6, 5, hair, (x, y) -> y <= 9 + dy);
                double[][] cl = {{9, 2.6}, {13, 1.2}, {18, 1.2}, {22.5, 2.6}, {6.5, 5}, {11, 4.2}, {16, 3.4}, {21, 4.2}, {25.5, 5}, {27.5, 7}, {7, 7.8}, {26.5, 8}, {12, 6.5}, {20.5, 6.5}};
                for (double[] p : cl) ell(p[0], p[1] + dy, 2.8, 2.7, hair);
                for (double[] p : cl) { px(p[0] - 1, p[1] - 1 + dy, hl); px(p[0], p[1] - 1 + dy, hl); px(p[0] + 1, p[1] + 1 + dy, shade(hair, .1)); }
                double[][] low = {{12, 8.6}, {15, 8.2}, {18, 8.2}, {21, 8.6}};
                for (double[] p : low) ell(p[0], p[1] + dy, 1.7, 1.5, hair);
                rect(8, 8 + dy, 1, 3, hair); rect(23, 8 + dy, 1, 3, hair);
            }
            case QUIFF -> {
                ell(15.5, 4.2 + dy, 7.8, 4.2, hair); ell(16, 7.4 + dy, 8.2, 4, hair, (x, y) -> y <= 8 + dy);
                ell(19, 3.4 + dy, 4.2, 2.6, hair);
                rect(7, 8 + dy, 2, 4, shade(hair, .1)); rect(23, 8 + dy, 2, 4, shade(hair, .1));
                for (int y = 1; y < 8; y += 2) for (int x = 8; x < 25; x++) if (hh(x, y, 9) > .35) px(x, y + dy, hl);
                for (int x = 10; x < 23; x++) px(x, 8 + dy, hair);
            }
        }
    }

    // ---------------------------------------------------------------- BACK
    private void back() {
        legsFront();
        int wt = s.torsoWidth(), x0 = 16 - wt / 2, t = 22 + pose.dy();
        rect(14, 19 + pose.dy(), 5, 6, shade(s.skin(), -.2));
        rect(x0, t, wt, 16, out.col());
        clear(x0, t, 1, 1); clear(x0 + wt - 1, t, 1, 1);
        rect(x0 + wt - 2, t + 2, 2, 13, shade(out.col(), -.14));
        for (int side = -1; side <= 1; side += 2) {
            arm(side < 0 ? x0 - 3 : x0 + wt, t + (side < 0 ? pose.lArm() : pose.rArm()), side);
        }
        backDetail(t, x0, wt);
        headBack();
    }

    private void backDetail(int t, int x0, int wt) {
        int col = out.col();
        switch (out.type()) {
            case HOODIE_CREAM, HOODIE_BLACK -> {
                ell(16, t + 1, 9.6, 3.8, shade(col, -.1)); ell(16, t + 3, 6.5, 2.4, shade(col, -.18));
                rect(16, t + 3, 1, 10, shade(col, -.2));
            }
            case TURTLENECK -> {
                for (int x = x0 + 1; x < x0 + wt - 1; x += 2) rect(x, t + 3, 1, 12, c("#d9d2c4"));
                rect(12, t - 3, 9, 5, col); for (int x = 12; x < 21; x += 2) rect(x, t - 3, 1, 5, c("#d9d2c4"));
            }
            case SUIT -> { rect(16, t + 2, 1, 13, c("#30323f")); rect(12, t + 13, 9, 1, c("#30323f")); rect(x0, t, wt, 1, c("#2a2c36")); }
            case WAFFLE_TEE -> {
                for (int y = t + 2; y < t + 16; y += 2) rect(x0 + 1, y, wt - 2, 1, c("#f5eedb"));
                for (int i = 0; i < 14; i++) { px(x0 + 2 + i, t + i, c("#15151a")); px(x0 + 3 + i, t + i, c("#15151a")); }
            }
            case ZIP_JACKET -> { rect(16, t + 1, 1, 14, shade(col, -.18)); rect(12, t - 1, 9, 2, c("#1b2338")); }
            case LINEN_SHIRT -> {
                for (int y = t + 1; y < t + 16; y++) for (int x = x0 + 1; x < x0 + wt - 1; x++) if (hh(x, y, 3) > .78) px(x, y, c("#e0d3b8"));
                rect(12, t - 1, 9, 2, c("#e6dac0")); rect(16, t + 2, 1, 12, c("#bcae92"));
            }
        }
    }

    private void headBack() {
        double cx = 16, cy = HY + pose.dy(), rx = s.headWidth();
        int icy = (int) cy, ew = s.bigEars() ? 3 : 2;
        rect((int) Math.round(cx - rx) - ew + 1, icy - 1, ew, 4, s.skin());
        rect((int) Math.round(cx + rx) - 1, icy - 1, ew, 4, s.skin());
        PixelCanvas.Mask inside = (x, y) -> insideHeadFront(x, y, cy);
        fill(inside, s.skin(), null);
        int bottom = switch (s.hairStyle()) { case WAVY_MOP -> icy + 5; case CURLY_CLOUD -> icy + 3; default -> icy + 3; };
        int hair = s.hair(), hl = s.hairHighlight();
        // the hair covers the back of the head down to the nape
        fill(inside, hair, (x, y) -> y <= bottom && (s.hairStyle() != HairStyle.WAVY_MOP || y <= icy + 3 || (x + y) % 4 < 3));
        ell(16, cy - 1, rx + .8, HRY - 1, hair, (x, y) -> y <= bottom);
        fill(inside, shade(hair, .1), (x, y) -> y > icy && y <= bottom && (x < 11 || x > 21) && s.hairStyle() != HairStyle.WAVY_MOP);
        hairFront();
        for (int i = 0; i < 12; i++) px(9 + hh(i, 1, 4) * 14, icy - 7 + hh(i, 2, 4) * 11, hl);
        px(15, icy + 4, shade(s.skin(), -.3)); px(16, icy + 4, shade(s.skin(), -.3));
    }

    // ---------------------------------------------------------------- SIDE (facing right)
    private void side() {
        int dy = pose.dy(), bw = Math.max(9, s.torsoWidth() - 5), x0 = 16 - bw / 2, t = 22 + dy;
        int legW = 4, near = x0 + 2 + pose.stride() / 2, far = x0 + 3 - pose.stride() / 2;
        int backLift = pose.stride() == 0 ? 0 : 1;
        // far arm and far leg (behind)
        sideLeg(far, legW, shade(out.pants(), -.28), shade(out.shoes(), -.2), pose.stride() > 0 ? backLift : 0);
        sideArm(x0 + bw / 2 - 1 - pose.swing(), t, true);
        // torso
        rect(14, 19 + dy, 4, 6, shade(s.skin(), -.2));
        rect(x0, t, bw, 16, out.col());
        clear(x0, t, 1, 1); clear(x0 + bw - 1, t, 1, 1);
        rect(x0, t + 2, 1, 13, shade(out.col(), -.14));
        sideDetail(t, x0, bw);
        sideLeg(near, legW, out.pants(), out.shoes(), pose.stride() < 0 ? backLift : 0);
        sideArm(x0 + bw / 2 - 1 + pose.swing(), t, false);
        headSide();
    }

    private void sideLeg(int x, int w, int pants, int shoes, int lift) {
        rect(x, 37, w, 15 - lift, pants);
        rect(x, 37, 1, 15 - lift, shade(pants, .06));
        rect(x + w - 1, 37, 1, 15 - lift, shade(pants, -.2));
        rect(x, 52 - lift, w + 2, 3, shoes);
        px(x + w, 52 - lift, shade(shoes, .3));
        rect(x, 54 - lift, w + 2, 1, shade(shoes, -.35));
    }

    private void sideArm(int ax, int t, boolean far) {
        int col = far ? shade(out.col(), -.22) : out.col(), skin = far ? shade(s.skin(), -.22) : s.skin();
        rect(ax, t + 1, 3, 15, col);
        if (out.shortSleeves()) {
            rect(ax, t + 6, 3, 10, skin);
        } else {
            rect(ax, t + 14, 3, 1, far ? shade(out.col(), -.3) : (out.cuff() != 0 ? out.cuff() : shade(out.col(), -.2)));
        }
        rect(ax, t + 16, 3, 3, skin);
        clear(ax + 2, t + 18, 1, 1);
    }

    private void sideDetail(int t, int x0, int bw) {
        int col = out.col();
        switch (out.type()) {
            case LINEN_SHIRT -> {
                for (int y = t + 1; y < t + 16; y++) for (int x = x0 + 1; x < x0 + bw - 1; x++) if (hh(x, y, 3) > .78) px(x, y, c("#e0d3b8"));
                rect(x0 + bw - 3, t - 1, 3, 2, c("#e6dac0")); rect(x0 + bw - 1, t + 4, 1, 11, c("#b9aa8d")); px(x0 + bw - 1, t + 7, c("#7d705a")); px(x0 + bw - 1, t + 10, c("#7d705a"));
            }
            case ZIP_JACKET -> { rect(x0 + bw - 2, t, 2, 15, c("#eceae3")); rect(x0 + bw - 3, t, 1, 15, c("#19213a")); rect(x0 + bw - 3, t - 1, 3, 2, c("#1b2338")); }
            case TURTLENECK -> {
                for (int y = t + 3; y < t + 15; y += 1) if (y % 2 == 0) px(x0 + 3, y, c("#d9d2c4"));
                rect(13, t - 3, 6, 5, col); for (int x = 13; x < 19; x += 2) rect(x, t - 3, 1, 5, c("#d9d2c4"));
            }
            case WAFFLE_TEE -> {
                for (int y = t + 2; y < t + 16; y += 2) rect(x0 + 1, y, bw - 2, 1, c("#f5eedb"));
                for (int i = 0; i < 14; i++) px(x0 + bw - 2 - i / 2, t + i, c("#15151a"));
            }
            case SUIT -> { rect(x0 + bw - 2, t + 1, 1, 10, c("#b3232b")); rect(x0 + bw - 3, t, 1, 14, c("#30323f")); px(x0 + bw - 2, t + 14, c("#3b3d4a")); }
            case HOODIE_CREAM, HOODIE_BLACK -> {
                ell(15, t + 1, 6, 3.2, shade(col, -.1));
                rect(x0 + 2, t + 10, bw - 3, 4, shade(col, -.09));
                rect(x0 + bw - 2, t + 4, 1, 8, out.type() == OutfitType.HOODIE_CREAM ? c("#f7f3e6") : c("#9a9aa6"));
            }
        }
    }

    private void headSide() {
        double dy = pose.dy(), cx = 17, cy = HY + dy, rxs = s.headWidth() * .86;
        int icy = (int) cy;
        PixelCanvas.Mask inside = (x, y) -> {
            double d = (y + .5 - cy) / HRY;
            if (d < -1 || d > 1) return false;
            double front = rxs * (1 - s.jaw() * .55 * Math.pow(Math.max(0, d), 1.6)), back = rxs + 1.2, e = (x + .5 - cx) / (x + .5 >= cx ? front : back);
            return e * e + d * d <= 1;
        };
        fill(inside, s.skin(), null);
        fill(inside, shade(s.skin(), -.16), (x, y) -> y > cy + HRY - 2 || x < cx - rxs + 1);
        // nose, eye, brow, mouth
        int face = (int) Math.round(cx + rxs);
        px(face, icy + 3, s.skin()); px(face + 1, icy + 4, shade(s.skin(), -.1)); px(face, icy + 4, s.skin());
        px(face + 1, icy + 3, shade(s.skin(), -.3));
        if (blink) rect(face - 3, icy + 2, 2, 1, c("#22150f"));
        else { rect(face - 3, icy + 1, 1, 2, s.eye()); px(face - 4, icy + 1, shade(s.skin(), -.25)); }
        rect(face - 5, icy - 1, 4, 2, s.browColor());
        int yM = icy + 6, lips = c("#a15c4c");
        rect(face - 2, yM, 2, 1, lips);
        // ear
        rect((int) cx - 4, icy, 2, 3, s.skin()); px((int) cx - 3, icy + 1, shade(s.skin(), -.3));
        beardSide(inside, face, icy, yM);
        hairSide(cx, icy, rxs);
    }

    private void beardSide(PixelCanvas.Mask inside, int face, int icy, int yM) {
        BeardStyle b = s.beardStyle();
        if (b == BeardStyle.NONE) return;
        double density = b == BeardStyle.CLEAN_FULL ? 1 : b == BeardStyle.SHORT_FULL ? .7 : b == BeardStyle.WISPY ? .4 : .2;
        for (int y = icy + 1; y <= icy + HRY; y++) {
            for (int x = face - 12; x <= face + 1; x++) {
                if (!inside.test(x, y) && !(x == face && y >= icy + 5)) continue;
                double top = b == BeardStyle.CLEAN_FULL ? icy + 2.2 + (x - (face - 10)) * .26 : icy + 4.5 + (x - (face - 10)) * .12 + 1;
                if (y < top || x < face - 9 || (x >= face - 2 && y >= yM && y <= yM)) continue;
                if (hh(x, y, 6) < density) px(x, y, s.beard());
            }
        }
        if (b == BeardStyle.CLEAN_FULL || b == BeardStyle.SHORT_FULL) { rect(face - 3, icy + 4, 3, 2, s.beard()); px(face, icy + 5, s.beard()); }
    }

    private void hairSide(double cx, int icy, double rxs) {
        int dy = pose.dy(), hair = s.hair(), hl = s.hairHighlight(), face = (int) Math.round(cx + rxs);
        switch (s.hairStyle()) {
            case TEXTURED_FORWARD -> {
                ell(cx - 1.5, 5.4 + dy, rxs + 1.4, 4.8, hair); ell(cx - 2, 8 + dy, rxs - .5, 4, hair, (x, y) -> y <= 9 + dy || x < cx - 3);
                rect((int) cx - 7, 8 + dy, 5, 6, hair);
                px(face - 1, 8 + dy, hair); px(face, 7 + dy, hair); px(face - 3, 6 + dy, hair);
                ell(cx - 3, 3.6 + dy, 4, 2, hl, (x, y) -> (x * 3 + y * 5) % 7 < 3);
            }
            case WAVY_MOP -> {
                ell(cx - 1.5, 6 + dy, rxs + 1.6, 6.4, hair, (x, y) -> y <= 9 + dy || x < cx - 3);
                double[][] bumps = {{cx - 4, 2.6, 3.4}, {cx, 1.6, 3.8}, {cx + 3, 3, 3.2}};
                for (double[] b : bumps) ell(b[0], b[1] + dy, b[2], b[2] * .9, hair);
                rect((int) cx - 8, 8 + dy, 6, 8, hair); rect(face - 3, 7 + dy, 4, 3, hair);
                ell(cx - 1, 5 + dy, rxs + 1, 5, hl, (x, y) -> y <= 7 + dy && (Math.floor((x + Math.sin(y * .8) * 2.4) / 3) + Math.floor(y / 3.4)) % 2 == 0 && hh(x, y, 2) > .35);
            }
            case CURLY_CLOUD -> {
                ell(cx - 1, 6.2 + dy, rxs + 2.4, 5, hair, (x, y) -> y <= 9 + dy || x < cx - 3);
                double[][] cl = {{cx - 8, 5}, {cx - 5, 2}, {cx - 1, 1.2}, {cx + 3, 2}, {cx + 6, 4.5}, {cx - 7, 8.5}, {cx - 3, 4}, {cx + 1, 3.6}, {cx + 4, 6.2}};
                for (double[] p : cl) ell(p[0], p[1] + dy, 2.8, 2.7, hair);
                for (double[] p : cl) { px(p[0] - 1, p[1] - 1 + dy, hl); px(p[0], p[1] - 1 + dy, hl); }
                rect((int) cx - 8, 9 + dy, 5, 4, hair);
            }
            case QUIFF -> {
                ell(cx - 1, 4.4 + dy, rxs + 1.2, 4.4, hair); ell(cx - 1, 7.6 + dy, rxs, 4, hair, (x, y) -> y <= 9 + dy || x < cx - 3);
                ell(cx + 3, 3 + dy, 4.2, 2.6, hair); rect((int) cx - 7, 8 + dy, 4, 5, shade(hair, .1));
                for (int y = 1; y < 8; y += 2) for (int x = (int) cx - 8; x < cx + 6; x++) if (hh(x, y, 9) > .4) px(x, y + dy, hl);
            }
        }
    }

    // ---------------------------------------------------------------- finishing
    /** Rim light on top-left edges, shadow on bottom-right edges, dark outline around the silhouette. */
    private void outline() {
        int[] src = cv.data().clone(), d = cv.data();
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int i = y * W + x;
                if ((src[i] >>> 24) != 0) {
                    boolean up = alpha(src, x, y - 1), left = alpha(src, x - 1, y), upLeft = alpha(src, x - 1, y - 1),
                            down = alpha(src, x, y + 1), right = alpha(src, x + 1, y), downRight = alpha(src, x + 1, y + 1);
                    double k = 0;
                    if (!upLeft && !up) k = .13; else if (!downRight && !down) k = -.22; else if (!right) k = -.12;
                    if (k != 0) d[i] = Argb.shade(src[i], k);
                } else if (alpha(src, x - 1, y) || alpha(src, x + 1, y) || alpha(src, x, y - 1) || alpha(src, x, y + 1)) {
                    d[i] = 0xFF17110F;
                }
            }
        }
    }

    private static boolean alpha(int[] a, int x, int y) {
        return x >= 0 && y >= 0 && x < W && y < H && (a[y * W + x] >>> 24) != 0;
    }
}
