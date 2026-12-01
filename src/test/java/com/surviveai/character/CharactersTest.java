package com.surviveai.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.pixel.PixelFormatException;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class CharactersTest {

    @Test
    void neutralExplorerIsAlwaysFirstAndNeedsNoFiles() {
        List<CharacterStyle> all = Characters.available();
        assertEquals("explorer", all.get(0).id());
        assertEquals("Explorer", all.get(0).name());
        assertTrue(all.get(0).palette().isEmpty());
        assertEquals(all.size(), all.stream().map(CharacterStyle::id).distinct().count(), "unique ids");
    }

    @Test
    void parsesNameAndSingleLetterPaletteKeys() {
        Properties p = new Properties();
        p.setProperty("name", "Test Hero");
        p.setProperty("H", "#102030");
        p.setProperty("T", "#ffffff");
        p.setProperty("notASymbol", "ignored");
        CharacterStyle s = Characters.fromProperties("test", p);
        assertEquals("Test Hero", s.name());
        assertEquals("test", s.id());
        assertEquals(2, s.palette().size());
        assertEquals(0xFF102030, s.palette().get('H'));
        assertEquals(0xFFFFFFFF, s.palette().get('T'));
    }

    @Test
    void missingNameFallsBackToIdAndBadColorIsRejected() {
        assertEquals("abc", Characters.fromProperties("abc", new Properties()).name());
        Properties bad = new Properties();
        bad.setProperty("H", "brown");
        assertThrows(PixelFormatException.class, () -> Characters.fromProperties("x", bad));
    }

    @Test
    void anyLocalTeamPaletteFileProducesAValidStyle() {
        // Passes both with and without the git-ignored local files: whatever is present must load cleanly.
        for (CharacterStyle s : Characters.available()) {
            assertTrue(s.name() != null && !s.name().isBlank());
        }
    }
}
