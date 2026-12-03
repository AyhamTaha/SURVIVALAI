package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class PackGroundTest {

    private static boolean blank(Sprite s) {
        return Arrays.stream(s.argb()).allMatch(c -> (c >>> 24) == 0);
    }

    @Test
    void groundIsDeterministicAndFullyOpaque() {
        TerrainMap t = IslandGenerator.generate(1).terrain();
        int[] a = PackGround.paint(t, 0);
        assertEquals(t.width() * 32 * t.height() * 32, a.length);
        assertArrayEquals(a, PackGround.paint(t, 0));
        assertTrue(Arrays.stream(a).allMatch(c -> (c >>> 24) == 255));
    }

    @Test
    void waterAnimates() {
        TerrainMap t = IslandGenerator.generate(1).terrain();
        assertFalse(Arrays.equals(PackGround.paint(t, 0), PackGround.paint(t, 2)));
    }

    @Test
    void everyObjectHasASprite() {
        for (Obj o : Obj.values()) {
            if (o == Obj.NONE) {
                continue;
            }
            for (int frame = 0; frame < 3; frame++) {
                assertFalse(blank(PackObjects.of(o, 2, frame)), o + " " + frame);
            }
        }
        assertFalse(blank(PackObjects.food()));
        assertFalse(blank(PackObjects.boat(1)));
        assertFalse(blank(PackObjects.flag(0)));
        assertFalse(blank(PackObjects.flower(1)));
        assertFalse(blank(PackObjects.dock(1, 0)));
        assertFalse(blank(PackObjects.dock(0, 1)));
    }

    @Test
    void fireFlickers() {
        assertFalse(Arrays.equals(PackObjects.of(Obj.FIRE, 0, 0).argb(), PackObjects.of(Obj.FIRE, 0, 1).argb()));
    }

    @Test
    void everyLevelPaints() {
        for (PlayableLevel level : PlayableLevels.all()) {
            assertEquals(level.map().width() * 32 * level.map().height() * 32, PackGround.paint(level.terrain(), 1).length);
        }
    }
}
