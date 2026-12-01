package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.character.BeardStyle;
import com.surviveai.character.CharacterSpec;
import com.surviveai.character.CharacterSpecs;
import com.surviveai.character.HairStyle;
import com.surviveai.character.OutfitType;
import com.surviveai.model.Direction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/** Uses only code-built specs, so it passes with or without the local (git-ignored) personal character files. */
class CharacterPainterTest {

    private static CharacterSpec spec(HairStyle h, BeardStyle b, List<OutfitType> outfits) {
        CharacterSpec d = CharacterSpec.explorer();
        return new CharacterSpec("t", "Test", d.skin(), 0xFF2A1D17, 0xFF52402F, 0xFF241A15, d.eye(), 7, .3, 14, h, b,
                d.browColor(), false, false, false, false, false, outfits);
    }

    private static boolean blank(Sprite s) {
        for (int c : s.argb()) {
            if ((c >>> 24) != 0) {
                return false;
            }
        }
        return true;
    }

    @Test
    void everyDirectionPoseAndFrameIsPaintedWithTheSameSize() {
        CharacterSpec s = CharacterSpec.explorer();
        for (Direction d : Direction.values()) {
            for (int f = 0; f < 4; f++) {
                Sprite walk = CharacterPainter.frame(s, 0, d, true, f, false);
                assertEquals(CharacterPainter.W, walk.width());
                assertEquals(CharacterPainter.H, walk.height());
                assertFalse(blank(walk), d + " walk " + f);
            }
            for (int f = 0; f < 2; f++) {
                assertFalse(blank(CharacterPainter.frame(s, 0, d, false, f, false)), d + " idle " + f);
            }
        }
    }

    @Test
    void leftIsTheMirrorOfRight() {
        CharacterSpec s = spec(HairStyle.WAVY_MOP, BeardStyle.CLEAN_FULL, List.of(OutfitType.LINEN_SHIRT));
        Sprite right = CharacterPainter.frame(s, 0, Direction.RIGHT, true, 1, false);
        Sprite left = CharacterPainter.frame(s, 0, Direction.LEFT, true, 1, false);
        PixelCanvas r = new PixelCanvas(right.width(), right.height(), right.argb().clone());
        assertArrayEquals(r.flipped().data(), left.argb());
    }

    @Test
    void walkCycleHasFourDistinctFramesAndIdleBreathes() {
        CharacterSpec s = CharacterSpec.explorer();
        for (Direction d : Direction.values()) {
            long distinct = java.util.stream.IntStream.range(0, 4)
                    .mapToObj(f -> Arrays.hashCode(CharacterPainter.frame(s, 0, d, true, f, false).argb())).distinct().count();
            assertTrue(distinct >= 3, d + ": walk frames should differ, got " + distinct);
            assertFalse(Arrays.equals(CharacterPainter.frame(s, 0, d, false, 0, false).argb(),
                    CharacterPainter.frame(s, 0, d, false, 1, false).argb()), d + ": idle breathes");
        }
    }

    @Test
    void blinkingChangesOnlyTheFrontAndSideFaces() {
        CharacterSpec s = CharacterSpec.explorer();
        assertFalse(Arrays.equals(CharacterPainter.frame(s, 0, Direction.DOWN, false, 0, false).argb(),
                CharacterPainter.frame(s, 0, Direction.DOWN, false, 0, true).argb()));
        assertArrayEquals(CharacterPainter.frame(s, 0, Direction.UP, false, 0, false).argb(),
                CharacterPainter.frame(s, 0, Direction.UP, false, 0, true).argb(), "the back of the head has no eyes");
    }

    @Test
    void hairStylesBeardsAndOutfitsLookDifferent() {
        for (Direction d : Direction.values()) {
            java.util.Set<Integer> hashes = new java.util.HashSet<>();
            for (HairStyle h : HairStyle.values()) {
                hashes.add(Arrays.hashCode(CharacterPainter.frame(spec(h, BeardStyle.NONE, List.of(OutfitType.WAFFLE_TEE)), 0, d, false, 0, false).argb()));
            }
            assertEquals(HairStyle.values().length, hashes.size(), d + ": every hair style is a different design");
        }
        int none = Arrays.hashCode(CharacterPainter.frame(spec(HairStyle.QUIFF, BeardStyle.NONE, List.of(OutfitType.SUIT)), 0, Direction.DOWN, false, 0, false).argb());
        for (BeardStyle b : new BeardStyle[] {BeardStyle.CLEAN_FULL, BeardStyle.SHORT_FULL, BeardStyle.WISPY, BeardStyle.LIGHT_STUBBLE}) {
            assertTrue(none != Arrays.hashCode(CharacterPainter.frame(spec(HairStyle.QUIFF, b, List.of(OutfitType.SUIT)), 0, Direction.DOWN, false, 0, false).argb()), b + " is visible");
        }
        List<Integer> outfits = new ArrayList<>();
        for (OutfitType o : OutfitType.values()) {
            for (Direction d : Direction.values()) {
                Sprite sp = CharacterPainter.frame(spec(HairStyle.QUIFF, BeardStyle.NONE, List.of(o)), 0, d, true, 0, false);
                assertFalse(blank(sp), o + " " + d);
            }
            outfits.add(Arrays.hashCode(CharacterPainter.frame(spec(HairStyle.QUIFF, BeardStyle.NONE, List.of(o)), 0, Direction.DOWN, false, 0, false).argb()));
        }
        assertEquals(OutfitType.values().length, outfits.stream().distinct().count());
    }

    @Test
    void cleanBeardStaysOnTheLowerFace() {
        // The beard must not climb toward the eyes: rows at and above the eye line (y = 12..13 in the body) stay free of beard color.
        CharacterSpec with = spec(HairStyle.TEXTURED_FORWARD, BeardStyle.CLEAN_FULL, List.of(OutfitType.LINEN_SHIRT));
        CharacterSpec without = spec(HairStyle.TEXTURED_FORWARD, BeardStyle.NONE, List.of(OutfitType.LINEN_SHIRT));
        Sprite a = CharacterPainter.frame(with, 0, Direction.DOWN, false, 0, false);
        Sprite b = CharacterPainter.frame(without, 0, Direction.DOWN, false, 0, false);
        int firstDifferingRow = -1;
        for (int y = 0; y < a.height() && firstDifferingRow < 0; y++) {
            for (int x = 0; x < a.width(); x++) {
                if (a.argb()[y * a.width() + x] != b.argb()[y * a.width() + x]) {
                    firstDifferingRow = y;
                    break;
                }
            }
        }
        assertTrue(firstDifferingRow >= 3 + 13, "beard starts below the eyes, first change at row " + firstDifferingRow);
    }

    @Test
    void specsParseFromProperties() {
        Properties p = new Properties();
        p.setProperty("name", "Tester");
        p.setProperty("skin", "#aabbcc");
        p.setProperty("hairStyle", "CURLY_CLOUD");
        p.setProperty("beardStyle", "WISPY");
        p.setProperty("outfits", "SUIT, HOODIE_BLACK");
        p.setProperty("headWidth", "7.8");
        p.setProperty("uniBrow", "true");
        CharacterSpec s = CharacterSpecs.fromProperties("tester", p);
        assertEquals("Tester", s.name());
        assertEquals(0xFFAABBCC, s.skin());
        assertEquals(HairStyle.CURLY_CLOUD, s.hairStyle());
        assertEquals(BeardStyle.WISPY, s.beardStyle());
        assertEquals(List.of(OutfitType.SUIT, OutfitType.HOODIE_BLACK), s.outfits());
        assertEquals(7.8, s.headWidth());
        assertTrue(s.uniBrow());
        assertEquals(OutfitType.HOODIE_BLACK, s.outfit(3), "outfit index wraps");
        assertEquals("explorer", CharacterSpecs.available().get(0).id());
    }
}
