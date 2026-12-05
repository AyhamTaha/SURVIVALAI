package com.surviveai.playback;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WalkRemarkTest {

    @Test
    void saysWhyTheRouteWasPlannedAgain() {
        assertEquals("Planning around the monster.", WalkRemark.of(true, false, false));
        assertEquals("The enemy moved. Replanning.", WalkRemark.of(true, true, false));
        assertEquals("No safe route. Taking the risk.", WalkRemark.of(false, true, false));
    }

    @Test
    void aHitDuringAWalkIsNeverHidden() {
        assertEquals("The monster hit me! -15 energy. Replanning.", WalkRemark.of(true, true, true));
        assertEquals("The monster hit me! -15 energy. No safe route. Taking the risk.", WalkRemark.of(false, true, true));
    }
}
