package com.surviveai.visual;

/** A small ground detail at pixel position (x, y) of the level. Static kinds are baked into the ground, animated ones are drawn each frame. */
public record DecorItem(Kind kind, int x, int y, int color, double r) {

    public enum Kind {
        BLADE(false), TUFT(true), FLOWER(true), FLOWER_WHITE(true), CLOVER(false), MUSHROOM(false), PEBBLE(false), FERN(true),
        LEAF(false), MOSS(false), DRY(false), SHELL(false), STAR(false), DRIFT(false), DUNE(false), REED(true), LOG(false);

        private final boolean animated;

        Kind(boolean animated) {
            this.animated = animated;
        }

        public boolean animated() {
            return animated;
        }
    }
}
