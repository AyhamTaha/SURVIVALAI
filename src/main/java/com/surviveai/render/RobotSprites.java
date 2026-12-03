package com.surviveai.render;

import com.surviveai.model.Direction;
import com.surviveai.visual.PackAssets;
import com.surviveai.visual.PackFile;
import com.surviveai.visual.Sprite;

/**
 * The AI Agent's body: frames cut from the pack's robot sheets (16 px, columns = down, up, left, right;
 * walk rows = animation frames) and doubled to game scale.
 */
public final class RobotSprites {
    private RobotSprites() {}

    private static final int S = 16;

    public static Sprite frame(Direction facing, boolean walking, int frame) {
        Sprite sheet = PackAssets.load(walking ? PackFile.ROBOT_WALK : PackFile.ROBOT_IDLE);
        int column = switch (facing) {
            case DOWN -> 0;
            case UP -> 1;
            case LEFT -> 2;
            case RIGHT -> 3;
        };
        int row = walking ? frame & 3 : 0;
        int[] out = new int[S * 2 * S * 2];
        for (int y = 0; y < S * 2; y++) {
            for (int x = 0; x < S * 2; x++) {
                out[y * S * 2 + x] = sheet.argb()[(row * S + y / 2) * sheet.width() + column * S + x / 2];
            }
        }
        return new Sprite(S * 2, S * 2, S, S * 2 - 3, out);
    }
}
