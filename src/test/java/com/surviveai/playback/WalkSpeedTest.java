package com.surviveai.playback;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.visual.MoveAnimator;
import org.junit.jupiter.api.Test;

class WalkSpeedTest {

    @Test
    void speedsCycleAndNormalIsTheUsualStep() {
        assertEquals(MoveAnimator.DURATION, WalkSpeed.NORMAL.secondsPerStep());
        assertTrue(WalkSpeed.SLOW.secondsPerStep() > 2 * MoveAnimator.DURATION);
        assertTrue(WalkSpeed.FAST.secondsPerStep() < MoveAnimator.DURATION);
        assertEquals(WalkSpeed.FAST, WalkSpeed.NORMAL.next());
        assertEquals(WalkSpeed.SLOW, WalkSpeed.FAST.next());
        assertEquals(WalkSpeed.NORMAL, WalkSpeed.SLOW.next());
    }

    @Test
    void aSlowerStepTakesLongerOnScreen() {
        MoveAnimator a = new MoveAnimator(0, 0);
        a.setDuration(1.0);
        a.moveTo(32, 0, 10);
        assertEquals(16, a.x(10.5), 1e-9);
        assertTrue(a.moving(10.9));
        assertFalse(a.moving(11.0));
    }
}
