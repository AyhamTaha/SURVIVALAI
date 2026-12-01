package com.surviveai.visual;

/**
 * A camera over the world (pixel coordinates). Pure math, no JavaFX. When the view is larger than the world the world
 * is centered; otherwise the camera never shows beyond the world edge.
 */
public final class Camera {
    private double x;
    private double y;
    private int viewW = 1;
    private int viewH = 1;
    private int worldW = 1;
    private int worldH = 1;
    private int margin;

    /** How far (in world pixels) the view may go past the world edge, so characters near the edge can be centered. */
    public void setMargin(int pixels) {
        margin = Math.max(0, pixels);
        clamp();
    }

    public void setWorld(int w, int h) {
        worldW = Math.max(1, w);
        worldH = Math.max(1, h);
        clamp();
    }

    public void setView(int w, int h) {
        viewW = Math.max(1, w);
        viewH = Math.max(1, h);
        clamp();
    }

    public int viewWidth() {
        return viewW;
    }

    public int viewHeight() {
        return viewH;
    }

    /** Top-left of the view in world pixels (rounded so pixels stay crisp). */
    public int x() {
        return (int) Math.round(x);
    }

    public int y() {
        return (int) Math.round(y);
    }

    public void centerOn(double wx, double wy) {
        x = wx - viewW / 2.0;
        y = wy - viewH / 2.0;
        clamp();
    }

    /** Moves a fraction k (0..1) of the way toward centering on the target. */
    public void follow(double wx, double wy, double k) {
        x += (wx - viewW / 2.0 - x) * k;
        y += (wy - viewH / 2.0 - y) * k;
        clamp();
    }

    public void pan(double dx, double dy) {
        x += dx;
        y += dy;
        clamp();
    }

    private void clamp() {
        x = viewW >= worldW ? (worldW - viewW) / 2.0 : Math.max(-margin, Math.min(worldW - viewW + margin, x));
        y = viewH >= worldH ? (worldH - viewH) / 2.0 : Math.max(-margin, Math.min(worldH - viewH + margin, y));
    }
}
