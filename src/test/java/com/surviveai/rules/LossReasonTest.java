package com.surviveai.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LossReasonTest {

    @Test
    void monsterHitsComeFirst() {
        assertEquals("The monster touched you once (-15 energy). The walk took 20 moves; the shortest route needs 28.",
                LossReason.of(20, 28, 1, true));
        assertEquals("The monster touched you 2 times (-15 energy each). The walk took 30 moves; the shortest route needs 28.",
                LossReason.of(30, 28, 2, true));
    }

    @Test
    void aLongWalkWithTheMonsterAroundSaysSo() {
        assertEquals("With the monster around, the walk took 60 moves; the shortest route needs 40. Every move costs energy.",
                LossReason.of(60, 40, 0, true));
    }

    @Test
    void aLongRouteWithoutAMonster() {
        assertEquals("This route took 76 moves; the shortest needs 40. Every move costs energy.",
                LossReason.of(76, 40, 0, false));
    }

    @Test
    void aShortWalkThatStillStarved() {
        assertEquals("Energy ran out after 20 moves; the exit needs at least 40. Pick up food on the way.",
                LossReason.of(20, 40, 0, false));
    }
}
