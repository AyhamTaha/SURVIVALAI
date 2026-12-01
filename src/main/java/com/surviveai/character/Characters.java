package com.surviveai.character;

import com.surviveai.pixel.PixelSheet;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * The characters the player can choose. Always contains the neutral "Explorer". Team characters are loaded
 * from palette files {@code /sprites/characters/<id>.properties}; those files are git-ignored (they are
 * derived from personal reference photos and the repository is public), so a fresh clone simply has no
 * team characters and the game still runs.
 */
public final class Characters {

    /** Ids looked up in /sprites/characters/. */
    public static final List<String> TEAM_IDS = List.of("mustafa", "luay", "rawad", "ayham");

    private Characters() {}

    public static CharacterStyle defaultStyle() {
        return new CharacterStyle("explorer", "Explorer", Map.of());
    }

    public static List<CharacterStyle> available() {
        List<CharacterStyle> list = new ArrayList<>();
        list.add(defaultStyle());
        for (String id : TEAM_IDS) {
            String path = "/sprites/characters/" + id + ".properties";
            try (InputStream in = Characters.class.getResourceAsStream(path)) {
                if (in != null) {
                    Properties p = new Properties();
                    p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                    list.add(fromProperties(id, p));
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("Skipping character " + id + ": " + e.getMessage());
            }
        }
        return list;
    }

    /** Keys: {@code name} plus one single-character key per palette symbol, values like #rrggbb. */
    static CharacterStyle fromProperties(String id, Properties p) {
        String name = p.getProperty("name", id);
        Map<Character, Integer> palette = new HashMap<>();
        for (String key : p.stringPropertyNames()) {
            if (key.length() == 1) {
                palette.put(key.charAt(0), PixelSheet.parseColor(p.getProperty(key)));
            }
        }
        return new CharacterStyle(id, name, palette);
    }
}
