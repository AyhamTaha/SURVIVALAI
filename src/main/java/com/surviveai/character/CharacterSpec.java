package com.surviveai.character;

import java.util.List;

/**
 * Everything the painter needs to draw one person: colors, face proportions, hair and beard construction,
 * build and outfits. Pure data. Personal specs are loaded from local git-ignored files, never from code.
 *
 * @param headWidth  horizontal head radius in pixels (about 6.8 narrow to 8 broad)
 * @param jaw        how much the face narrows toward the chin (0 = square, 0.35 = long oval)
 * @param torsoWidth shoulder width in pixels (13 slim to 17 broad)
 */
public record CharacterSpec(String id, String name, int skin, int hair, int hairHighlight, int beard, int eye,
                            double headWidth, double jaw, int torsoWidth, HairStyle hairStyle, BeardStyle beardStyle,
                            int browColor, boolean straightBrows, boolean uniBrow, boolean bigEars,
                            boolean smile, boolean smirk, List<OutfitType> outfits,
                            boolean narrowEyes, boolean longNose) {

    public CharacterSpec {
        if (outfits == null || outfits.isEmpty()) {
            throw new IllegalArgumentException("a character needs at least one outfit");
        }
        outfits = List.copyOf(outfits);
    }

    /** A character with ordinary eyes and nose. */
    public CharacterSpec(String id, String name, int skin, int hair, int hairHighlight, int beard, int eye,
                         double headWidth, double jaw, int torsoWidth, HairStyle hairStyle, BeardStyle beardStyle,
                         int browColor, boolean straightBrows, boolean uniBrow, boolean bigEars,
                         boolean smile, boolean smirk, List<OutfitType> outfits) {
        this(id, name, skin, hair, hairHighlight, beard, eye, headWidth, jaw, torsoWidth, hairStyle, beardStyle,
                browColor, straightBrows, uniBrow, bigEars, smile, smirk, outfits, false, false);
    }

    public OutfitType outfit(int index) {
        return outfits.get(Math.floorMod(index, outfits.size()));
    }

    /** The neutral built-in character, always available (no local files needed). */
    public static CharacterSpec explorer() {
        return new CharacterSpec("explorer", "Explorer", 0xFFE0B08A, 0xFF6B4A2B, 0xFF8A6540, 0xFF6B4A2B, 0xFF3A2416,
                7.4, .24, 14, HairStyle.TEXTURED_FORWARD, BeardStyle.NONE, 0xFF4A3220, false, false, false, false, false,
                List.of(OutfitType.WAFFLE_TEE, OutfitType.ZIP_JACKET));
    }
}
