package com.surviveai.character;

import com.surviveai.pixel.PixelSheet;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Loads the playable characters. The neutral Explorer is built in; the team characters come from
 * {@code /sprites/characters/<id>.character} files. Those files describe real people, so they are git-ignored
 * (the repository is public): a fresh clone simply has no team characters and the game still runs.
 */
public final class CharacterSpecs {
    private CharacterSpecs() {}

    public static final List<String> TEAM_IDS = List.of("mustafa", "luay", "rawad", "ayham");

    public static List<CharacterSpec> available() {
        List<CharacterSpec> list = new ArrayList<>();
        list.add(CharacterSpec.explorer());
        for (String id : TEAM_IDS) {
            try (InputStream in = CharacterSpecs.class.getResourceAsStream("/sprites/characters/" + id + ".character")) {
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

    /** Keys: name, skin, hair, hairHighlight, beard, eye, brow (#rrggbb); headWidth, jaw, torsoWidth; hairStyle, beardStyle, outfits (comma list); flags. */
    public static CharacterSpec fromProperties(String id, Properties p) {
        CharacterSpec d = CharacterSpec.explorer();
        List<OutfitType> outfits = new ArrayList<>();
        for (String o : p.getProperty("outfits", "").split(",")) {
            if (!o.isBlank()) {
                outfits.add(OutfitType.valueOf(o.trim()));
            }
        }
        if (outfits.isEmpty()) {
            outfits = d.outfits();
        }
        return new CharacterSpec(id, p.getProperty("name", id),
                color(p, "skin", d.skin()), color(p, "hair", d.hair()), color(p, "hairHighlight", d.hairHighlight()),
                color(p, "beard", d.beard()), color(p, "eye", d.eye()),
                Double.parseDouble(p.getProperty("headWidth", String.valueOf(d.headWidth()))),
                Double.parseDouble(p.getProperty("jaw", String.valueOf(d.jaw()))),
                Integer.parseInt(p.getProperty("torsoWidth", String.valueOf(d.torsoWidth()))),
                HairStyle.valueOf(p.getProperty("hairStyle", d.hairStyle().name())),
                BeardStyle.valueOf(p.getProperty("beardStyle", d.beardStyle().name())),
                color(p, "brow", d.browColor()),
                Boolean.parseBoolean(p.getProperty("straightBrows", "false")), Boolean.parseBoolean(p.getProperty("uniBrow", "false")),
                Boolean.parseBoolean(p.getProperty("bigEars", "false")), Boolean.parseBoolean(p.getProperty("smile", "false")),
                Boolean.parseBoolean(p.getProperty("smirk", "false")), outfits,
                Boolean.parseBoolean(p.getProperty("narrowEyes", "false")), Boolean.parseBoolean(p.getProperty("longNose", "false")));
    }

    private static int color(Properties p, String key, int fallback) {
        String v = p.getProperty(key);
        return v == null ? fallback : PixelSheet.parseColor(v);
    }
}
