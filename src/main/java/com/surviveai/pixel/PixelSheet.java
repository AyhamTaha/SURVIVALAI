package com.surviveai.pixel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A text file of pixel-art sprites ("ASCII art with a palette"). Pure Java, no JavaFX, so it is testable;
 * the render layer turns the pixel arrays into images.
 *
 * Format (one sheet per file):
 * <pre>
 * # comment
 * @palette
 * . = transparent
 * o = #1b1d23
 * @sprite name [mirror] [extends otherName]
 * gggg gggg gggg gggg      (spaces are ignored; one line = one pixel row)
 * row 14: ...oPPP..PPPo... (only for 'extends': replaces that 1-based row of the base sprite)
 * </pre>
 * A "mirror" sprite lists only the left half of each row; the right half is its mirror image.
 */
public final class PixelSheet {

    private final Map<Character, Integer> palette;
    private final Map<String, List<String>> sprites;

    private PixelSheet(Map<Character, Integer> palette, Map<String, List<String>> sprites) {
        this.palette = palette;
        this.sprites = sprites;
    }

    public Set<String> names() {
        return Collections.unmodifiableSet(sprites.keySet());
    }

    public Map<Character, Integer> palette() {
        return Collections.unmodifiableMap(palette);
    }

    public boolean has(String name) {
        return sprites.containsKey(name);
    }

    public int width(String name) {
        return rows(name).get(0).length();
    }

    public int height(String name) {
        return rows(name).size();
    }

    /** Renders sprite {@code name} to ARGB pixels [y][x]; {@code overrides} replace palette colors (character skins). */
    public int[][] render(String name, Map<Character, Integer> overrides) {
        List<String> rows = rows(name);
        int[][] px = new int[rows.size()][rows.get(0).length()];
        for (int y = 0; y < rows.size(); y++) {
            for (int x = 0; x < px[y].length; x++) {
                char c = rows.get(y).charAt(x);
                Integer color = overrides.get(c);
                px[y][x] = color != null ? color : palette.get(c);
            }
        }
        return px;
    }

    public int[][] render(String name) {
        return render(name, Map.of());
    }

    private List<String> rows(String name) {
        List<String> rows = sprites.get(name);
        if (rows == null) {
            throw new IllegalArgumentException("Unknown sprite: " + name);
        }
        return rows;
    }

    /** Parses a color: "transparent" or "#rrggbb". Returns ARGB. */
    public static int parseColor(String text) {
        String t = text.trim();
        if (t.equalsIgnoreCase("transparent")) {
            return 0;
        }
        if (!t.matches("#[0-9a-fA-F]{6}")) {
            throw new PixelFormatException("Bad color '" + text + "' (use #rrggbb or transparent)");
        }
        return 0xFF000000 | Integer.parseInt(t.substring(1), 16);
    }

    public static PixelSheet parse(String text) {
        Map<Character, Integer> palette = new LinkedHashMap<>();
        Map<String, List<String>> sprites = new LinkedHashMap<>();
        String section = "";
        String current = null;
        boolean mirror = false;
        boolean extendsBase = false;
        List<String> rows = null;
        int lineNo = 0;

        for (String raw : text.split("\\R")) {
            lineNo++;
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("@")) {
                if (current != null) {
                    finish(current, rows, palette, sprites);
                    current = null;
                }
                String[] parts = line.split("\\s+");
                if (parts[0].equals("@palette")) {
                    section = "palette";
                } else if (parts[0].equals("@sprite") && parts.length >= 2) {
                    section = "sprite";
                    current = parts[1];
                    if (sprites.containsKey(current)) {
                        throw new PixelFormatException("Line " + lineNo + ": duplicate sprite " + current);
                    }
                    mirror = false;
                    extendsBase = false;
                    rows = new ArrayList<>();
                    for (int i = 2; i < parts.length; i++) {
                        if (parts[i].equals("mirror")) {
                            mirror = true;
                        } else if (parts[i].equals("extends") && i + 1 < parts.length) {
                            String base = parts[++i];
                            List<String> baseRows = sprites.get(base);
                            if (baseRows == null) {
                                throw new PixelFormatException("Line " + lineNo + ": unknown base sprite " + base);
                            }
                            rows = new ArrayList<>(baseRows);
                            extendsBase = true;
                        } else {
                            throw new PixelFormatException("Line " + lineNo + ": unexpected '" + parts[i] + "'");
                        }
                    }
                    if (mirror && extendsBase) {
                        throw new PixelFormatException("Line " + lineNo + ": a sprite cannot be both mirror and extends");
                    }
                } else {
                    throw new PixelFormatException("Line " + lineNo + ": unknown directive " + parts[0]);
                }
                continue;
            }
            if (section.equals("palette")) {
                int eq = line.indexOf('=');
                if (eq != 1 && !(eq == 2 && line.charAt(1) == ' ')) {
                    throw new PixelFormatException("Line " + lineNo + ": palette entry must look like 'x = #rrggbb'");
                }
                palette.put(line.charAt(0), parseColor(line.substring(eq + 1)));
            } else if (section.equals("sprite") && current != null) {
                if (extendsBase && line.startsWith("row ")) {
                    int colon = line.indexOf(':');
                    if (colon < 0) {
                        throw new PixelFormatException("Line " + lineNo + ": expected 'row N: pattern'");
                    }
                    int n = Integer.parseInt(line.substring(4, colon).trim());
                    String pattern = line.substring(colon + 1).replace(" ", "");
                    if (n < 1 || n > rows.size()) {
                        throw new PixelFormatException("Line " + lineNo + ": row " + n + " out of range");
                    }
                    if (pattern.length() != rows.get(0).length()) {
                        throw new PixelFormatException("Line " + lineNo + ": override row has width "
                                + pattern.length() + ", expected " + rows.get(0).length());
                    }
                    rows.set(n - 1, pattern);
                } else {
                    String row = line.replace(" ", "");
                    rows.add(mirror ? row + new StringBuilder(row).reverse() : row);
                }
            } else {
                throw new PixelFormatException("Line " + lineNo + ": content outside any section");
            }
        }
        if (current != null) {
            finish(current, rows, palette, sprites);
        }
        return new PixelSheet(palette, sprites);
    }

    private static void finish(String name, List<String> rows, Map<Character, Integer> palette,
                               Map<String, List<String>> sprites) {
        if (rows.isEmpty()) {
            throw new PixelFormatException("Sprite " + name + " has no rows");
        }
        int w = rows.get(0).length();
        for (int i = 0; i < rows.size(); i++) {
            String r = rows.get(i);
            if (r.length() != w) {
                throw new PixelFormatException("Sprite " + name + ": row " + (i + 1) + " has width " + r.length()
                        + ", expected " + w);
            }
            for (char c : r.toCharArray()) {
                if (!palette.containsKey(c)) {
                    throw new PixelFormatException("Sprite " + name + ": symbol '" + c + "' is not in the palette");
                }
            }
        }
        sprites.put(name, List.copyOf(rows));
    }

    /** Mirrors pixels left-right (used to turn "facing right" into "facing left"). */
    public static int[][] flipX(int[][] px) {
        int[][] out = new int[px.length][];
        for (int y = 0; y < px.length; y++) {
            out[y] = new int[px[y].length];
            for (int x = 0; x < px[y].length; x++) {
                out[y][px[y].length - 1 - x] = px[y][x];
            }
        }
        return out;
    }
}
