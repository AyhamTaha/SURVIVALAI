package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.character.BeardStyle;
import com.surviveai.character.CharacterSpec;
import com.surviveai.character.CharacterSpecs;
import com.surviveai.character.HairStyle;
import com.surviveai.character.OutfitType;
import com.surviveai.model.Direction;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Code-built specs only: no local (git-ignored) personal character file is needed. */
class PortraitPainterTest {

    private static CharacterSpec spec(HairStyle h, BeardStyle b, OutfitType o, boolean narrowEyes, boolean longNose) {
        CharacterSpec d = CharacterSpec.explorer();
        return new CharacterSpec("t", "Test", d.skin(), d.hair(), d.hairHighlight(), d.beard(), d.eye(), 7, .3, 14, h, b,
                d.browColor(), false, false, false, false, false, List.of(o), narrowEyes, longNose);
    }

    private static int hash(CharacterSpec s) {
        return Arrays.hashCode(PortraitPainter.paint(s, 0).argb());
    }

    @Test
    void portraitHasFixedSizeAndIsNotBlank() {
        Sprite p = PortraitPainter.paint(CharacterSpec.explorer(), 0);
        assertEquals(88, p.width());
        assertEquals(92, p.height());
        assertTrue(Arrays.stream(p.argb()).filter(c -> (c >>> 24) != 0).count() > 88 * 92 / 4);
    }

    @Test
    void worldSpriteIsDrawnOnThePackSizedCanvas() {
        Sprite s = CharacterPainter.frame(CharacterSpec.explorer(), 0, Direction.DOWN, false, 0, false);
        assertEquals(32, s.width());
        assertEquals(64, s.height());
        assertEquals(16, s.anchorX());
        assertEquals(61, s.anchorY());
    }

    @Test
    void everyHairBeardAndOutfitLooksDifferent() {
        Set<Integer> seen = new HashSet<>();
        for (HairStyle h : HairStyle.values()) {
            seen.add(hash(spec(h, BeardStyle.NONE, OutfitType.SUIT, false, false)));
        }
        assertEquals(HairStyle.values().length, seen.size(), "hair");
        seen.clear();
        for (BeardStyle b : BeardStyle.values()) {
            seen.add(hash(spec(HairStyle.QUIFF, b, OutfitType.SUIT, false, false)));
        }
        assertEquals(BeardStyle.values().length, seen.size(), "beard");
        seen.clear();
        for (OutfitType o : OutfitType.values()) {
            seen.add(hash(spec(HairStyle.QUIFF, BeardStyle.NONE, o, false, false)));
        }
        assertEquals(OutfitType.values().length, seen.size(), "outfit");
    }

    @Test
    void newFlagsDefaultToFalse() {
        CharacterSpec s = CharacterSpecs.fromProperties("plain", new Properties());
        assertFalse(s.narrowEyes());
        assertFalse(s.longNose());
        assertFalse(CharacterSpec.explorer().narrowEyes());
    }

    @Test
    void newFlagsChangeThePortrait() {
        Properties p = new Properties();
        p.setProperty("narrowEyes", "true");
        p.setProperty("longNose", "true");
        CharacterSpec parsed = CharacterSpecs.fromProperties("x", p);
        assertTrue(parsed.narrowEyes());
        assertTrue(parsed.longNose());
        int plain = hash(spec(HairStyle.QUIFF, BeardStyle.NONE, OutfitType.SUIT, false, false));
        assertTrue(plain != hash(spec(HairStyle.QUIFF, BeardStyle.NONE, OutfitType.SUIT, true, false)), "narrow eyes");
        assertTrue(plain != hash(spec(HairStyle.QUIFF, BeardStyle.NONE, OutfitType.SUIT, false, true)), "long nose");
    }

    @Test
    void badEnumValueIsRejected() {
        Properties p = new Properties();
        p.setProperty("hairStyle", "NOPE");
        assertThrows(IllegalArgumentException.class, () -> CharacterSpecs.fromProperties("bad", p));
    }
}
