package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PaintingTest {

    @Test
    void noiseIsDeterministicAndInRange() {
        for (int i = 0; i < 200; i++) {
            double h = Noise.hash(i, i * 3, 5), v = Noise.value(i * 2.3, i * 1.1, 14, 3);
            assertTrue(h >= 0 && h < 1);
            assertTrue(v >= 0 && v <= 1);
            assertEquals(h, Noise.hash(i, i * 3, 5));
        }
        assertFalse(Noise.dither(0, 0, 0));
        assertTrue(Noise.dither(1, 1, 1.01));
    }

    @Test
    void colorHelpers() {
        assertEquals(0xFF336699, Argb.hex("#336699"));
        assertTrue((Argb.shade(0xFF808080, .5) & 255) > 0x80);
        assertTrue((Argb.shade(0xFF808080, -.5) & 255) < 0x80);
        assertEquals(0xFF00FF00, Argb.over(0xFFFF0000, 0xFF00FF00));
        assertEquals(0xFFFF0000, Argb.over(0xFFFF0000, 0x00000000));
        int half = Argb.over(0xFF000000, 0x80FFFFFF);
        assertEquals(255, half >>> 24);
        assertTrue((half & 255) > 100 && (half & 255) < 160);
    }

    @Test
    void canvasDrawsClipsAndFlips() {
        PixelCanvas c = new PixelCanvas(4, 2);
        c.px(0, 0, 0xFFFF0000);
        c.px(-1, 0, 0xFFFFFFFF);
        c.px(9, 9, 0xFFFFFFFF);
        assertEquals(0xFFFF0000, c.get(0, 0));
        assertEquals(0xFFFF0000, c.flipped().get(3, 0));
        assertFalse(c.isBlank());
        c.clear();
        assertTrue(c.isBlank());
    }
}
