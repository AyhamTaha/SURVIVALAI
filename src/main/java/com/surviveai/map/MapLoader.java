package com.surviveai.map;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Parses text maps. Legend: '#' wall, '.' floor, 'F' food, 'S' start, 'E' exit.
 * Exactly one S and one E are required; all rows must have the same length.
 */
public final class MapLoader {

    private MapLoader() {}

    public static GameMap parse(String text) {
        if (text == null || text.isBlank()) {
            throw new MapFormatException("Map text is empty");
        }
        String[] rows = text.strip().split("\\R");
        int height = rows.length;
        int width = rows[0].length();
        TileType[][] tiles = new TileType[height][width];
        Position start = null;
        Position exit = null;

        for (int y = 0; y < height; y++) {
            String row = rows[y];
            if (row.length() != width) {
                throw new MapFormatException("Row " + y + " has length " + row.length() + ", expected " + width);
            }
            for (int x = 0; x < width; x++) {
                char c = row.charAt(x);
                switch (c) {
                    case '#' -> tiles[y][x] = TileType.WALL;
                    case '.' -> tiles[y][x] = TileType.FLOOR;
                    case 'F' -> tiles[y][x] = TileType.FOOD;
                    case 'S' -> {
                        if (start != null) {
                            throw new MapFormatException("More than one start 'S' (second at " + x + "," + y + ")");
                        }
                        start = new Position(x, y);
                        tiles[y][x] = TileType.FLOOR;
                    }
                    case 'E' -> {
                        if (exit != null) {
                            throw new MapFormatException("More than one exit 'E' (second at " + x + "," + y + ")");
                        }
                        exit = new Position(x, y);
                        tiles[y][x] = TileType.FLOOR;
                    }
                    default -> throw new MapFormatException("Unknown character '" + c + "' at " + x + "," + y);
                }
            }
        }
        if (start == null) {
            throw new MapFormatException("Map has no start 'S'");
        }
        if (exit == null) {
            throw new MapFormatException("Map has no exit 'E'");
        }
        return new GameMap(tiles, start, exit);
    }

    /** Loads a map from the classpath, e.g. "/maps/level1.txt". */
    public static GameMap loadResource(String path) {
        try (InputStream in = MapLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new MapFormatException("Map resource not found: " + path);
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new MapFormatException("Could not read map " + path + ": " + e.getMessage());
        }
    }
}
