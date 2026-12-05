package com.surviveai.visual;

/**
 * Smooth movement between cells for the renderer. The game logic moves a character one cell at once; this class
 * only interpolates how it LOOKS, so the rules stay discrete and testable. Times are in seconds.
 */
public final class MoveAnimator {

    public static final double DURATION = 0.14;

    private double fromX;
    private double fromY;
    private double toX;
    private double toY;
    private double startTime = -1000;
    private double duration = DURATION;
    private int steps;

    public MoveAnimator(double x, double y) {
        teleport(x, y);
    }

    public void teleport(double x, double y) {
        fromX = toX = x;
        fromY = toY = y;
        startTime = -1000;
    }

    /** Starts gliding to a new position; a move in progress continues from where it is now. */
    public void moveTo(double x, double y, double now) {
        fromX = x(now);
        fromY = y(now);
        toX = x;
        toY = y;
        startTime = now;
        steps++;
    }

    /** Seconds one step takes on screen, from the next move on. */
    public void setDuration(double seconds) {
        duration = seconds;
    }

    private double progress(double now) {
        return Math.max(0, Math.min(1, (now - startTime) / duration));
    }

    public boolean moving(double now) {
        return progress(now) < 1;
    }

    /** True once the glide is mostly done, so the next step may be accepted without a visible stop. */
    public boolean readyForNext(double now) {
        return progress(now) >= .65;
    }

    public double x(double now) {
        return fromX + (toX - fromX) * progress(now);
    }

    public double y(double now) {
        return fromY + (toY - fromY) * progress(now);
    }

    /** Walk-cycle frame 0..3: two frames per cell, alternating which foot leads on every cell. */
    public int walkFrame(double now) {
        return (steps & 1) * 2 + (progress(now) < .5 ? 0 : 1);
    }
}
