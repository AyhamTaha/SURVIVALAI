package com.surviveai.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.visual.Sprite;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class EnemySpritesTest {

    private static boolean drawn(Sprite s) {
        return Arrays.stream(s.argb()).anyMatch(p -> (p >>> 24) != 0);
    }

    @Test
    void everyFrameOfEveryPoseIsDrawn() {
        for (EnemySprites.Pose pose : EnemySprites.Pose.values()) {
            for (int f = 0; f < EnemySprites.frames(pose); f++) {
                Sprite s = EnemySprites.frame(pose, f);
                assertEquals(50, s.width(), pose + " " + f);
                assertEquals(50, s.height(), pose + " " + f);
                assertTrue(drawn(s), pose + " " + f);
            }
        }
    }

    @Test
    void framesWrapAround() {
        int n = EnemySprites.frames(EnemySprites.Pose.WALK);
        assertArrayEquals(EnemySprites.frame(EnemySprites.Pose.WALK, 1).argb(),
                EnemySprites.frame(EnemySprites.Pose.WALK, n + 1).argb());
        assertFalse(Arrays.equals(EnemySprites.frame(EnemySprites.Pose.IDLE, 0).argb(),
                EnemySprites.frame(EnemySprites.Pose.HURT, 0).argb()));
    }
}
