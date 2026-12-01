package com.surviveai.pixel;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class PixelSheetTest {

    private static final String PALETTE = """
            @palette
            . = transparent
            a = #ff0000
            b = #00ff00
            """;

    @Test
    void parsesColorsAndRendersPixels() {
        PixelSheet s = PixelSheet.parse(PALETTE + """
                @sprite dot
                a.
                .b
                """);
        assertEquals(2, s.width("dot"));
        assertEquals(2, s.height("dot"));
        int[][] px = s.render("dot");
        assertEquals(0xFFFF0000, px[0][0]);
        assertEquals(0, px[0][1]);
        assertEquals(0xFF00FF00, px[1][1]);
    }

    @Test
    void spacesAreIgnoredAndCommentsSkipped() {
        PixelSheet s = PixelSheet.parse("# hello\n" + PALETTE + "@sprite x\n# row comment\na a . b\n");
        assertEquals(4, s.width("x"));
    }

    @Test
    void mirrorBuildsTheRightHalf() {
        PixelSheet s = PixelSheet.parse(PALETTE + """
                @sprite sym mirror
                a.
                ab
                """);
        assertEquals(4, s.width("sym"));
        int[][] px = s.render("sym");
        assertArrayEquals(new int[] {0xFFFF0000, 0, 0, 0xFFFF0000}, px[0]);
        assertArrayEquals(new int[] {0xFFFF0000, 0xFF00FF00, 0xFF00FF00, 0xFFFF0000}, px[1]);
    }

    @Test
    void extendsReplacesChosenRowsOnly() {
        PixelSheet s = PixelSheet.parse(PALETTE + """
                @sprite base
                aaaa
                bbbb
                @sprite walk extends base
                row 2: b..b
                """);
        assertArrayEquals(s.render("base")[0], s.render("walk")[0]);
        assertArrayEquals(new int[] {0xFF00FF00, 0, 0, 0xFF00FF00}, s.render("walk")[1]);
        assertEquals(0xFF00FF00, s.render("base")[1][1], "base sprite must stay unchanged");
    }

    @Test
    void paletteOverridesRecolorWithoutChangingShape() {
        PixelSheet s = PixelSheet.parse(PALETTE + "@sprite x\nab\n");
        int[][] px = s.render("x", Map.of('a', 0xFF123456));
        assertEquals(0xFF123456, px[0][0]);
        assertEquals(0xFF00FF00, px[0][1]);
    }

    @Test
    void flipXMirrorsRows() {
        int[][] flipped = PixelSheet.flipX(new int[][] {{1, 2, 3}});
        assertArrayEquals(new int[] {3, 2, 1}, flipped[0]);
    }

    @Test
    void rejectsMalformedSheets() {
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse(PALETTE + "@sprite x\naa\na\n"));      // ragged
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse(PALETTE + "@sprite x\naz\n"));          // unknown symbol
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse(PALETTE + "@sprite x\n"));              // no rows
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse("@palette\na = red\n"));                // bad color
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse(PALETTE + "@sprite x\na\n@sprite x\na\n")); // duplicate
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse(PALETTE + "@sprite y extends nope\n"));
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse(PALETTE + "@sprite b\naa\n@sprite y extends b\nrow 1: a\n"));
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse("aaaa\n"));                              // outside section
        assertThrows(PixelFormatException.class, () -> PixelSheet.parse("@wat\n"));
    }

    @Test
    void unknownSpriteNameFails() {
        PixelSheet s = PixelSheet.parse(PALETTE + "@sprite x\na\n");
        assertTrue(s.has("x"));
        assertThrows(IllegalArgumentException.class, () -> s.render("missing"));
    }
}
