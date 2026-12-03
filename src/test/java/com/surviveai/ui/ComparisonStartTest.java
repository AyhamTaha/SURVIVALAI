package com.surviveai.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.model.Direction;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameStatus;
import org.junit.jupiter.api.Test;

class ComparisonStartTest {

    private final PlayableLevel level = PlayableLevels.all().get(2);

    @Test
    void duringAGameTheAlgorithmsStartWhereThePlayerStands() {
        GameEngine game = level.newEngine();
        game.tryMove(Direction.RIGHT);
        assertSame(game, GameView.comparisonStart(level, game));
    }

    @Test
    void afterTheGameIsOverTheyStartOverFromTheLevelStart() {
        GameEngine game = level.newEngine();
        game.damage(1000);
        assertEquals(GameStatus.LOST, game.status());
        GameEngine from = GameView.comparisonStart(level, game);
        assertEquals(level.map().start(), from.player());
        assertEquals(level.rules().startEnergy(), from.energy());
        assertEquals(GameStatus.PLAYING, from.status());
    }
}
