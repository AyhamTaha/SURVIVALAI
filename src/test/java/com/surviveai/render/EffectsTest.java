package com.surviveai.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.visual.Weather;
import org.junit.jupiter.api.Test;

class EffectsTest {

    @Test
    void fogOnLevelTwoRainOnLevelThreeOtherwiseClear() {
        assertEquals(Weather.CLEAR, Weather.forLevel(0));
        assertEquals(Weather.FOG, Weather.forLevel(1));
        assertEquals(Weather.RAIN, Weather.forLevel(2));
        assertEquals(Weather.CLEAR, Weather.forLevel(3));
    }

    @Test
    void rainDropsStayAroundTheViewAndKeepFalling() {
        for (int i = 0; i < 90; i++) {
            for (double t = 0; t < 60; t += .37) {
                double[] d = Effects.drop(i, t, 640, 360);
                assertTrue(d[0] >= -30 && d[0] <= 670, "x " + d[0]);
                assertTrue(d[1] >= -10 && d[1] <= 370, "y " + d[1]);
            }
        }
        assertTrue(Effects.drop(1, 0.01, 640, 360)[1] != Effects.drop(1, 0, 640, 360)[1]);
    }

    @Test
    void theSparkTravelsAlongThePathFromStartToEnd() {
        double[] xs = {0, 32, 32}, ys = {0, 0, 32};
        double[] start = Effects.along(xs, ys, 0), middle = Effects.along(xs, ys, 1.5), wrapped = Effects.along(xs, ys, 2);
        assertEquals(0, start[0], 1e-9);
        assertEquals(32, middle[0], 1e-9);
        assertEquals(16, middle[1], 1e-9);
        assertEquals(0, wrapped[0], 1e-9, "starts again after the last cell");
    }
}
