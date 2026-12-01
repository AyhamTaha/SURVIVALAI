package com.surviveai.character;

import java.util.Map;

/**
 * How a playable character looks: a name plus palette overrides applied to the shared hero template
 * (hair, skin, beard, clothes colors). The shape never changes, only colors, so adding a character is a
 * small text file. Empty palette = the template's own neutral colors.
 *
 * @param palette symbol (see hero.pix) to ARGB color
 */
public record CharacterStyle(String id, String name, Map<Character, Integer> palette) {

    public CharacterStyle {
        palette = Map.copyOf(palette);
    }
}
