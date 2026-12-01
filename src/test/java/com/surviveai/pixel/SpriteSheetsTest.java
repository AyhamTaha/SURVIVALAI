package com.surviveai.pixel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The shipped sprite files must parse and follow the asset spec (16x16, every symbol defined). */
class SpriteSheetsTest {

    private static PixelSheet load(String resource) throws IOException {
        try (InputStream in = SpriteSheetsTest.class.getResourceAsStream(resource)) {
            assertTrue(in != null, resource + " must exist");
            return PixelSheet.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void tileSheetHasAllTilesAt16x16() throws IOException {
        PixelSheet s = load("/sprites/tiles.pix");
        for (String name : List.of("grass0", "grass1", "grass2", "tree", "rock", "food", "exit")) {
            assertTrue(s.has(name), "missing tile " + name);
            assertEquals(16, s.width(name), name + " width");
            assertEquals(16, s.height(name), name + " height");
        }
    }

    @Test
    void heroTemplateHasThreeViewsWithTwoFramesAt16x16() throws IOException {
        PixelSheet s = load("/sprites/hero.pix");
        for (String view : List.of("front", "back", "side")) {
            for (int frame = 0; frame <= 1; frame++) {
                String name = view + frame;
                assertTrue(s.has(name), "missing " + name);
                assertEquals(16, s.width(name), name + " width");
                assertEquals(16, s.height(name), name + " height");
            }
        }
    }

    @Test
    void groundTilesAreFullyOpaque() throws IOException {
        PixelSheet s = load("/sprites/tiles.pix");
        for (String name : List.of("grass0", "grass1", "grass2", "tree", "rock", "food", "exit")) {
            for (int[] row : s.render(name)) {
                for (int px : row) {
                    assertTrue((px >>> 24) == 0xFF, name + " must have no transparent pixels");
                }
            }
        }
    }

    @Test
    void heroFrontViewIsLeftRightSymmetric() throws IOException {
        int[][] px = load("/sprites/hero.pix").render("front0");
        for (int[] row : px) {
            for (int x = 0; x < 8; x++) {
                assertEquals(row[x], row[15 - x]);
            }
        }
    }
}
