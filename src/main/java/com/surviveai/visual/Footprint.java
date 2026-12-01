package com.surviveai.visual;

/** A footprint left on the ground at world pixel (x, y) at time {@code born} (seconds); it fades away. */
public record Footprint(double x, double y, double born, boolean left) {
    public static final double LIFETIME = 7;
}
