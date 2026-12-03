package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PackAssetsTest {

    @Test
    void everyPackFileLoads() {
        for (PackFile f : PackFile.values()) {
            assertTrue(PackAssets.load(f).width() > 0, f.toString());
        }
    }

    @Test
    void sheetsHaveTheExpectedFrameSizes() {
        assertEquals(250, PackAssets.load(PackFile.ENEMY_IDLE).width());
        assertEquals(50, PackAssets.load(PackFile.ENEMY_IDLE).height());
        assertEquals(64, PackAssets.load(PackFile.ROBOT_WALK).width());
        assertEquals(64, PackAssets.load(PackFile.ROBOT_WALK).height());
    }

    @Test
    void fontAndLicenceAreBundled() {
        assertNotNull(PackAssetsTest.class.getResource("/pack/font/NormalFont.ttf"));
        assertNotNull(PackAssetsTest.class.getResource("/pack/LICENSE.txt"));
    }
}
