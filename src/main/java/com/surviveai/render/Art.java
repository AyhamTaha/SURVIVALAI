package com.surviveai.render;

import com.surviveai.character.CharacterStyle;
import com.surviveai.model.Direction;
import com.surviveai.model.TileType;
import com.surviveai.pixel.PixelSheet;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/**
 * Loads the pixel-art sheets and hands out images. Rendering concern only: game logic never sees these.
 * Which variant a cell gets is a pure function of its coordinates, so a level always looks the same.
 */
public final class Art {

    private final PixelSheet tiles;
    private final PixelSheet hero;
    private final Map<String, Image> cache = new HashMap<>();

    private Art(PixelSheet tiles, PixelSheet hero) {
        this.tiles = tiles;
        this.hero = hero;
    }

    /** Loads /sprites/tiles.pix and /sprites/hero.pix from the classpath. */
    public static Art load() throws IOException {
        return new Art(read("/sprites/tiles.pix"), read("/sprites/hero.pix"));
    }

    private static PixelSheet read(String path) throws IOException {
        try (InputStream in = Art.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Missing resource " + path);
            }
            return PixelSheet.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    /** Tile image for a cell. FLOOR gets one of three grass variants, WALL a tree or a rock. */
    public Image tile(TileType type, int x, int y) {
        int h = (x * 73856093 ^ y * 19349663) & 0x7fffffff;
        return switch (type) {
            case FLOOR -> tileImage(h % 20 < 12 ? "grass0" : h % 20 < 17 ? "grass1" : "grass2");
            case WALL -> tileImage(h % 5 == 0 ? "rock" : "tree");
            case FOOD -> tileImage("food");
        };
    }

    public Image exit() {
        return tileImage("exit");
    }

    /** Character image for a facing direction and walk frame (0 or 1). LEFT is RIGHT mirrored. */
    public Image hero(CharacterStyle style, Direction facing, int frame) {
        int f = frame & 1;
        String key = "hero:" + style.id() + ":" + facing + ":" + f;
        Image cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        String sprite = switch (facing) {
            case DOWN -> "front" + f;
            case UP -> "back" + f;
            case LEFT, RIGHT -> "side" + f;
        };
        int[][] px = hero.render(sprite, style.palette());
        if (facing == Direction.LEFT) {
            px = PixelSheet.flipX(px);
        }
        Image image = toImage(px);
        cache.put(key, image);
        return image;
    }

    private Image tileImage(String name) {
        return cache.computeIfAbsent("tile:" + name, k -> toImage(tiles.render(name)));
    }

    private static Image toImage(int[][] px) {
        WritableImage img = new WritableImage(px[0].length, px.length);
        PixelWriter w = img.getPixelWriter();
        for (int y = 0; y < px.length; y++) {
            for (int x = 0; x < px[y].length; x++) {
                w.setArgb(x, y, px[y][x]);
            }
        }
        return img;
    }
}
