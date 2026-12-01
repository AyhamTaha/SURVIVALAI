package com.surviveai.visual;

import com.surviveai.visual.DecorItem.Kind;
import java.util.ArrayList;
import java.util.List;

/** Generates and paints the small details that make the ground feel alive (all deterministic). */
public final class Decor {
    private Decor() {}

    private static final int T = GroundLayer.TILE;
    private static final int[] FLOWERS = {Argb.hex("#ffe76a"), Argb.hex("#ffffff"), Argb.hex("#ff9ec7"), Argb.hex("#a9c7ff"), Argb.hex("#ffb36b")};

    public static List<DecorItem> generate(TerrainMap t) {
        List<DecorItem> items = new ArrayList<>();
        for (int ty = 0; ty < t.height(); ty++) {
            for (int tx = 0; tx < t.width(); tx++) {
                Ground gt = t.ground(tx, ty);
                Obj o = t.object(tx, ty);
                if (gt == Ground.WATER || (o != Obj.NONE && o != Obj.BUSH)) {
                    continue;
                }
                int count = switch (gt) {
                    case MEADOW -> 6; case FOREST -> 3; case HIGHLAND -> 4; case SAND -> 2; case SWAMP -> 3; default -> 1;
                };
                for (int k = 0; k < count; k++) {
                    int x = tx * T + 3 + (int) Math.floor(Noise.hash(tx, ty, 100 + k) * 26);
                    int y = ty * T + 6 + (int) Math.floor(Noise.hash(tx, ty, 200 + k) * 24);
                    double r = Noise.hash(tx, ty, 300 + k);
                    Kind kind = switch (gt) {
                        case MEADOW -> r < .35 ? Kind.BLADE : r < .6 ? Kind.FLOWER : r < .78 ? Kind.TUFT : r < .86 ? Kind.CLOVER : r < .93 ? Kind.MUSHROOM : Kind.PEBBLE;
                        case FOREST -> r < .3 ? Kind.FERN : r < .45 ? Kind.MUSHROOM : r < .7 ? Kind.LEAF : r < .85 ? Kind.BLADE : Kind.MOSS;
                        case HIGHLAND -> r < .45 ? Kind.PEBBLE : r < .75 ? Kind.DRY : r < .9 ? Kind.BLADE : Kind.FLOWER_WHITE;
                        case SAND -> r < .3 ? Kind.SHELL : r < .6 ? Kind.PEBBLE : r < .7 ? Kind.STAR : r < .8 ? Kind.DRIFT : Kind.DUNE;
                        case SWAMP -> r < .35 ? Kind.REED : r < .5 ? Kind.MUSHROOM : r < .75 ? Kind.TUFT : Kind.PEBBLE;
                        default -> Kind.PEBBLE;
                    };
                    items.add(new DecorItem(kind, x, y, FLOWERS[(tx + ty + k) % 5], Noise.hash(tx, ty, 400 + k)));
                }
                // an occasional fallen log on open forest and meadow ground
                if ((gt == Ground.FOREST || gt == Ground.MEADOW) && o == Obj.NONE && Noise.hash(tx, ty, 777) > .975) {
                    items.add(new DecorItem(Kind.LOG, tx * T + 8 + (int) (Noise.hash(tx, ty, 778) * 8), ty * T + 22, 0, Noise.hash(tx, ty, 779)));
                }
            }
        }
        return items;
    }

    /** Paints all static (non-animated) details into the ground pixels. */
    public static void bake(GroundLayer g, List<DecorItem> items) {
        PixelCanvas c = new PixelCanvas(g.width(), g.height(), g.argb());
        for (DecorItem d : items) {
            if (d.kind().animated() || g.water()[Math.max(0, Math.min(g.height() - 1, d.y())) * g.width() + Math.max(0, Math.min(g.width() - 1, d.x()))]) {
                continue;
            }
            paint(c, d, 0, d.x(), d.y());
        }
    }

    /** Small sprite for an animated kind at animation frame 0..2 (anchor at the bottom center). */
    public static Sprite sprite(DecorItem d, int frame) {
        PixelCanvas c = new PixelCanvas(13, 14);
        paint(c, d, frame, 6, 12);
        return new Sprite(c.width(), c.height(), 6, 12, c.data());
    }

    private static void paint(PixelCanvas c, DecorItem d, int frame, int x, int y) {
        int sw = frame == 1 ? 1 : frame == 2 ? -1 : 0;
        switch (d.kind()) {
            case BLADE -> { c.px(x, y, Argb.hex("#3b7a2e")); c.px(x - 1, y - 1, Argb.hex("#4c9638")); c.px(x + 1, y - 1, Argb.hex("#4c9638")); c.px(x, y - 2, Argb.hex("#7dc454")); }
            case TUFT -> {
                for (int q = -1; q <= 1; q++) { c.px(x + q, y, Argb.hex("#3b7a2e")); }
                c.px(x - 1 + sw, y - 2, Argb.hex("#5cae43")); c.px(x + sw, y - 3, Argb.hex("#7dc454")); c.px(x + 1 + sw, y - 2, Argb.hex("#5cae43")); c.px(x, y - 1, Argb.hex("#4c9638"));
            }
            case FLOWER, FLOWER_WHITE -> {
                int b = frame == 1 ? -1 : 0, cc = d.kind() == Kind.FLOWER_WHITE ? 0xFFFFFFFF : d.color();
                c.px(x, y, Argb.hex("#3b7a30")); c.px(x, y - 1, Argb.hex("#3b7a30"));
                c.px(x - 1, y - 2 + b, cc); c.px(x + 1, y - 2 + b, cc); c.px(x, y - 3 + b, cc); c.px(x, y - 2 + b, Argb.hex("#fff2a8"));
            }
            case CLOVER -> { c.px(x, y, Argb.hex("#2f7a38")); c.px(x + 1, y, Argb.hex("#3b8f44")); c.px(x, y - 1, Argb.hex("#3b8f44")); }
            case MUSHROOM -> {
                c.rect(x, y - 2, 2, 3, Argb.hex("#efe6d4")); c.ellipse(x + 1, y - 3, 3, 2, Argb.hex("#c8372d"));
                c.px(x, y - 4, 0xFFFFFFFF); c.px(x + 2, y - 3, 0xFFFFFFFF);
            }
            case PEBBLE -> { c.px(x, y, Argb.hex("#9aa0a8")); c.px(x + 1, y, Argb.hex("#767c86")); c.px(x, y - 1, Argb.hex("#c3c8cf")); }
            case FERN -> {
                for (int q = -3; q <= 3; q++) { c.px(x + q, y - Math.abs(q) + (Math.abs(q) > 1 ? sw : 0), Argb.hex("#3f9455")); }
                c.px(x, y - 4, Argb.hex("#5cc06c")); c.px(x - 2, y - 3, Argb.hex("#2f7a45")); c.px(x + 2, y - 3, Argb.hex("#2f7a45"));
            }
            case LEAF -> { c.px(x, y, d.r() > .5 ? Argb.hex("#a8742a") : Argb.hex("#8a5a22")); c.px(x + 1, y, Argb.hex("#c8943a")); }
            case MOSS -> { c.px(x, y, Argb.hex("#5d9446")); c.px(x + 1, y, Argb.hex("#76ae58")); c.px(x, y + 1, Argb.hex("#4a7a38")); }
            case DRY -> { c.px(x, y, Argb.hex("#b0a060")); c.px(x - 1, y - 1, Argb.hex("#c9b870")); c.px(x + 1, y - 2, Argb.hex("#d6c680")); }
            case SHELL -> { c.px(x, y, Argb.hex("#f4d5c4")); c.px(x + 1, y, Argb.hex("#e8b8a2")); c.px(x, y - 1, Argb.hex("#fff0e6")); }
            case STAR -> { int s = Argb.hex("#f08a5a"); c.px(x, y, s); c.px(x - 1, y, s); c.px(x + 1, y, s); c.px(x, y - 1, s); c.px(x, y + 1, s); }
            case DRIFT -> { c.rect(x, y, 6, 2, Argb.hex("#b89b74")); c.rect(x + 1, y - 1, 3, 1, Argb.hex("#d6bd96")); }
            case DUNE -> { c.px(x, y, Argb.hex("#c9b27a")); c.px(x + 1, y - 1, Argb.hex("#c9b27a")); c.px(x - 1, y - 1, Argb.hex("#b89c62")); }
            case REED -> {
                c.rect(x + sw, y - 8, 1, 8, Argb.hex("#5a8a3a")); c.rect(x + sw, y - 10, 1, 3, Argb.hex("#6b4a2b")); c.rect(x + 2, y - 6, 1, 6, Argb.hex("#6aa044"));
            }
            case LOG -> {
                c.rect(x - 8, y - 5, 18, 5, Argb.hex("#7a5330")); c.rect(x - 8, y - 5, 18, 1, Argb.hex("#9a7144")); c.rect(x - 8, y - 1, 18, 1, Argb.hex("#4a3118"));
                c.ellipse(x + 10, y - 3, 2, 3, Argb.hex("#c9a06a")); c.px(x + 10, y - 3, Argb.hex("#8a6238"));
                for (int i = 0; i < 4; i++) { c.px(x - 6 + i * 3, y - 3, Argb.hex("#5d3f22")); }
                c.px(x - 3, y - 6, Argb.hex("#5d9446")); c.px(x - 2, y - 6, Argb.hex("#5d9446")); c.px(x + 3, y - 6, Argb.hex("#5d9446"));
            }
        }
    }
}
