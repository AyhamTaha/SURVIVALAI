package com.surviveai.render;

import com.surviveai.visual.PackAssets;
import com.surviveai.visual.PackFile;
import com.surviveai.visual.Sprite;

/** The red one-eyed monster: 50 px frames cut from the pack's strips, standing on its feet at the anchor. */
public final class EnemySprites {
    private EnemySprites() {}

    private static final int S = 50;
    private static final int ANCHOR_X = 25;
    private static final int ANCHOR_Y = 41;

    public enum Pose { IDLE, WALK, HURT }

    private static PackFile file(Pose pose) {
        return switch (pose) {
            case IDLE -> PackFile.ENEMY_IDLE;
            case WALK -> PackFile.ENEMY_WALK;
            case HURT -> PackFile.ENEMY_HIT;
        };
    }

    public static int frames(Pose pose) {
        return PackAssets.load(file(pose)).width() / S;
    }

    public static Sprite frame(Pose pose, int frame) {
        Sprite sheet = PackAssets.load(file(pose));
        int column = Math.floorMod(frame, sheet.width() / S);
        int[] out = new int[S * S];
        for (int y = 0; y < S; y++) {
            System.arraycopy(sheet.argb(), y * sheet.width() + column * S, out, y * S, S);
        }
        return new Sprite(S, S, ANCHOR_X, ANCHOR_Y, out);
    }
}
