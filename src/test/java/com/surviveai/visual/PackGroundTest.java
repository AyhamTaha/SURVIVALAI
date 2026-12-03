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
    void aShoreTurnsTheInnerCornerWhereOnlyTheDiagonalIsLand() {
        TerrainMap t = PlayableLevels.all().get(3).terrain();
        assertTrue(t.ground(8, 13) == Ground.WATER && t.ground(9, 13) == Ground.WATER && t.ground(8, 12) == Ground.WATER
                && t.ground(9, 12) != Ground.WATER, "the island pond this test looks at");
        int[] px = PackGround.paint(t, 0);
        int width = t.width() * 32;
        int openWater = px[14 * 32 * width + 7 * 32];                  // corner of a cell with water all around
        int innerCorner = px[13 * 32 * width + 8 * 32 + 31];           // top right pixel, next to the diagonal land
        assertTrue(openWater != innerCorner, "the corner is flat water, so the shore breaks off in a square");
    }

    @Test
    void swampMudStopsInARaggedEdgeBeforeThePondGrass() {
        TerrainMap t = PlayableLevels.all().get(3).terrain();
        assertTrue(t.ground(6, 11) == Ground.SWAMP && t.ground(6, 12) == Ground.WATER, "the island pond");
        int[] px = PackGround.paint(t, 0);
        int width = t.width() * 32;
        int grass = px[12 * 32 * width + 6 * 32 + 16];                  // top of the water cell is its grass bank
        long greenAbove = java.util.stream.IntStream.range(0, 32)
                .filter(i -> px[(12 * 32 - 1) * width + 6 * 32 + i] == grass).count();
        assertTrue(greenAbove >= 12, "mud runs straight into the bank in a ruled line (" + greenAbove + " grass pixels)");
    }

    @Test
    void highlandHasARaggedEdgeAgainstSwampToo() {
        TerrainMap t = PlayableLevels.all().get(3).terrain();
        assertTrue(t.ground(12, 14) == Ground.HIGHLAND && t.ground(11, 14) == Ground.SWAMP, "beside the island pond");
        int[] px = PackGround.paint(t, 0);
        int width = t.width() * 32;
        long green = java.util.stream.IntStream.range(0, 32)
                .filter(i -> px[(14 * 32 + i) * width + 12 * 32] == Argb.hex("#aabc3a")).count();
        assertTrue(green >= 24, "highland meets swamp in a ruled line (" + green + " grass pixels)");
    }

    @Test
    void everyLevelPaints() {
        for (PlayableLevel level : PlayableLevels.all()) {
            assertEquals(level.map().width() * 32 * level.map().height() * 32, PackGround.paint(level.terrain(), 1).length);
        }
    }
}
