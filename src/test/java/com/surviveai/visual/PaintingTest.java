package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaintingTest {

    private static boolean blank(Sprite s) {
        for (int c : s.argb()) {
            if ((c >>> 24) != 0) {
                return false;
            }
        }
        return true;
    }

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

    @Test
    void groundCoversTheWholeLevelAndWaterIsSeparate() {
        IslandGenerator.Island island = IslandGenerator.generate(1);
        GroundLayer g = GroundPainter.paint(island.terrain());
        assertEquals(IslandGenerator.WIDTH * 32, g.width());
        assertEquals(IslandGenerator.HEIGHT * 32, g.height());
        int water = 0;
        for (int i = 0; i < g.argb().length; i++) {
            if (g.water()[i]) {
                water++;
                assertEquals(0, g.argb()[i], "water pixels are painted by the water animation");
                assertTrue(g.depth()[i] >= 0);
            } else {
                assertEquals(255, g.argb()[i] >>> 24, "land pixels are opaque");
            }
        }
        assertTrue(water > 20000, "lagoon and pond: " + water);
        GroundLayer again = GroundPainter.paint(island.terrain());
        assertArrayEquals(g.argb(), again.argb());
    }

    @Test
    void waterAnimationChangesOverTimeOnlyOnWater() {
        GroundLayer g = GroundPainter.paint(IslandGenerator.generate(1).terrain());
        int[] a = new int[g.argb().length], b = new int[g.argb().length];
        GroundPainter.paintWater(g, 0, a);
        GroundPainter.paintWater(g, 1.3, b);
        boolean changed = false;
        for (int i = 0; i < a.length; i++) {
            if (!g.water()[i]) {
                assertEquals(0, a[i]);
            } else {
                assertEquals(255, a[i] >>> 24);
                changed |= a[i] != b[i];
            }
        }
        assertTrue(changed, "water must move");
    }

    @Test
    void everyObjectSpriteIsPaintedAndDeterministic() {
        for (Obj o : Obj.values()) {
            if (o == Obj.NONE) {
                continue;
            }
            for (int frame = 0; frame < ObjectSprites.FRAMES; frame++) {
                Sprite s = ObjectSprites.of(o, 2, frame);
                assertFalse(blank(s), o + " frame " + frame);
                assertTrue(s.anchorX() >= 0 && s.anchorX() < s.width() && s.anchorY() >= 0 && s.anchorY() < s.height());
                assertArrayEquals(s.argb(), ObjectSprites.of(o, 2, frame).argb());
            }
        }
        assertFalse(blank(ObjectSprites.foodBush()));
        assertFalse(blank(ObjectSprites.flag(0)));
        assertFalse(blank(ObjectSprites.boat(1)));
        assertFalse(blank(ObjectSprites.dock(1, 0)));
        assertFalse(blank(ObjectSprites.dock(0, 1)));
    }

    @Test
    void treesSwayAndVariantsDiffer() {
        assertFalse(java.util.Arrays.equals(ObjectSprites.oak(0, 0).argb(), ObjectSprites.oak(0, 1).argb()), "oak sways");
        assertFalse(java.util.Arrays.equals(ObjectSprites.pine(0, 0).argb(), ObjectSprites.pine(0, 2).argb()), "pine sways");
        assertFalse(java.util.Arrays.equals(ObjectSprites.oak(0, 0).argb(), ObjectSprites.oak(1, 0).argb()), "oak variants differ");
        assertFalse(java.util.Arrays.equals(ObjectSprites.campfire(0).argb(), ObjectSprites.campfire(1).argb()), "fire flickers");
    }

    @Test
    void decorIsDeterministicStaysOnLandAndBakesIntoGround() {
        TerrainMap t = IslandGenerator.generate(1).terrain();
        List<DecorItem> a = Decor.generate(t), b = Decor.generate(t);
        assertEquals(a, b);
        assertTrue(a.size() > 500, "plenty of details: " + a.size());
        assertTrue(a.stream().anyMatch(d -> d.kind() == DecorItem.Kind.LOG), "fallen logs exist");
        assertTrue(a.stream().anyMatch(d -> d.kind() == DecorItem.Kind.FLOWER));
        GroundLayer g = GroundPainter.paint(t);
        int[] before = g.argb().clone();
        Decor.bake(g, a);
        assertFalse(java.util.Arrays.equals(before, g.argb()), "baking changes the ground");
        for (DecorItem d : a) {
            if (d.kind().animated()) {
                assertFalse(blank(Decor.sprite(d, 0)), d.kind().toString());
            }
        }
        assertNotEquals(0, a.stream().filter(d -> d.kind().animated()).count());
    }
}
