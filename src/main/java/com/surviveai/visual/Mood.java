package com.surviveai.visual;

/** Time-of-day lighting of the scene (purely visual). */
public enum Mood {
    DAY, GOLDEN, NIGHT;

    public Mood next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
