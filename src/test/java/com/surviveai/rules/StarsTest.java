package com.surviveai.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StarsTest {

    @Test
    void starsFollowTheRule() {
        assertEquals(3, Stars.of(GameStatus.WON, 40, 40));
        assertEquals(2, Stars.of(GameStatus.WON, 50, 40));
        assertEquals(1, Stars.of(GameStatus.WON, 51, 40));
        assertEquals(0, Stars.of(GameStatus.LOST, 10, 40));
        assertEquals(0, Stars.of(GameStatus.PLAYING, 0, 40));
    }
}
