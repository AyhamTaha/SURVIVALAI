package com.surviveai.visual;

import static com.surviveai.visual.Brush.mix;
import static com.surviveai.visual.Brush.rgb;

import com.surviveai.character.CharacterSpec;
import com.surviveai.character.OutfitType;
import java.awt.Color;

/** The colours and proportions both hero painters share, all derived from a {@link CharacterSpec}. */
record HeroLook(CharacterSpec spec, OutfitType outfit, Color skin, Color skinShadow, Color skinLight,
                Color hair, Color hairShadow, Color hairLight, Color brow, Color iris, Color beard,
                Color cloth, Color clothShadow, Color clothLight, Color pants, Color shoes,
                double faceHalf, double jawHalf, double neckHalf, double shoulderHalf) {

    static HeroLook of(CharacterSpec s, int outfitIndex) {
        OutfitType o = s.outfit(outfitIndex);
        Color skin = new Color(s.skin()), hair = new Color(s.hair());
        Color shadow = new Color((int) (skin.getRed() * .88), (int) (skin.getGreen() * .80), (int) (skin.getBlue() * .77));
        Color light = new Color(skin.getRed() + (255 - skin.getRed()) / 2, skin.getGreen() + (int) ((255 - skin.getGreen()) * .38),
                skin.getBlue() + (255 - skin.getBlue()) / 3);
        // cloth, cloth shadow, cloth light, trousers, shoes
        int[] c = switch (o) {
            case SUIT -> new int[] {0x2b2a35, 0x1a1922, 0x45435a, 0x2a2933, 0x2a1a16};
            case TURTLENECK -> new int[] {0xf1eee8, 0xcbc6c4, 0xffffff, 0x3d517c, 0xe8e4de};
            case HOODIE_CREAM -> new int[] {0xeee5cc, 0xc9bc9d, 0xfffae8, 0x34384a, 0xf2f0ea};
            case HOODIE_BLACK -> new int[] {0x2a2932, 0x17161d, 0x474553, 0x2c2f3a, 0xe6e6e6};
            case LINEN_SHIRT -> new int[] {0xd8c7b2, 0xb29d88, 0xeee0cd, 0x4a4c58, 0x6a4430};
            case WAFFLE_TEE -> new int[] {0xe9e0c8, 0xc3b79b, 0xfbf5e2, 0x2b3040, 0x26272d};
            case ZIP_JACKET -> new int[] {0x2c3a5c, 0x1b2540, 0x47598a, 0x2a3144, 0xe8e8e8};
        };
        int torso = s.torsoWidth();
        return new HeroLook(s, o, skin, shadow, light, hair, mix(hair, Color.BLACK, .38), new Color(s.hairHighlight()),
                new Color(s.browColor()), new Color(s.eye()), new Color(s.beard()),
                rgb(c[0]), rgb(c[1]), rgb(c[2]), rgb(c[3]), rgb(c[4]),
                17 + (s.headWidth() - 6.9) * 2.3, 13 - s.jaw() * 18, 8 + (torso - 13) * .9, 35 + (torso - 13) * 1.5);
    }

    /** Broad faces get the wider chibi head. */
    boolean broad() {
        return spec.headWidth() >= 7.8;
    }
}
