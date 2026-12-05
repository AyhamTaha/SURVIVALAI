package com.surviveai.playback;

import com.surviveai.visual.MoveAnimator;

/** How fast the AI Agent walks on screen. Only the picture changes: the rules still move one cell per step. */
public enum WalkSpeed {
    SLOW(0.40), NORMAL(MoveAnimator.DURATION), FAST(0.07);

    private final double secondsPerStep;

    WalkSpeed(double secondsPerStep) {
        this.secondsPerStep = secondsPerStep;
    }

    public double secondsPerStep() {
        return secondsPerStep;
    }

    public WalkSpeed next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
