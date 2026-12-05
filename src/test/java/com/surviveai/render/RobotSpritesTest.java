package com.surviveai.render;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.Direction;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class RobotSpritesTest {

    @Test
    void theRobotIsSteelAndNeverGreen() {
        for (Direction facing : Direction.values()) {
            for (int frame = 0; frame < 4; frame++) {
                for (boolean walking : new boolean[] {false, true}) {
                    int[] px = RobotSprites.frame(facing, walking, frame).argb();
                    assertTrue(Arrays.stream(px).noneMatch(RobotSpritesTest::greenish), "green pixel " + facing + " " + frame);
                    assertTrue(Arrays.stream(px).anyMatch(RobotSpritesTest::silver), "no silver " + facing + " " + frame);
                }
            }
        }
    }

    @Test
    void theEyesGlowBlueSoTheRobotIsNotMistakenForTheRedMonster() {
        int[] px = RobotSprites.frame(Direction.DOWN, false, 0).argb();
        assertTrue(Arrays.stream(px).anyMatch(c -> opaque(c) && blue(c) > 220 && red(c) < 130));
        assertTrue(Arrays.stream(px).noneMatch(c -> opaque(c) && red(c) > 180 && green(c) < 90));
    }

    private static boolean opaque(int c) { return (c >>> 24) == 255; }
    private static int red(int c) { return c >> 16 & 255; }
    private static int green(int c) { return c >> 8 & 255; }
    private static int blue(int c) { return c & 255; }
    private static boolean greenish(int c) { return opaque(c) && green(c) > red(c) + 20 && green(c) > blue(c) + 10; }
    private static boolean silver(int c) { return opaque(c) && red(c) > 200 && green(c) > 210 && blue(c) > 220; }
}
