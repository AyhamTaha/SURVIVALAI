package com.surviveai.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.AStarSearch;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnergyRulesTest {

    private static Position p(int x, int y) {
        return new Position(x, y);
    }

    private static GameEngine engine(String map, int max, int start, int cost, int restore) {
        return new GameEngine(MapLoader.parse(map), new GameRules(max, start, cost, restore));
    }

    @Test
    void defaultRules() {
        GameRules d = GameRules.defaults();
        assertEquals(40, d.maxEnergy());
        assertEquals(30, d.startEnergy());
        assertEquals(1, d.moveCost());
        assertEquals(10, d.foodRestore());
    }

    @Test
    void rulesAreValidated() {
        assertThrows(IllegalArgumentException.class, () -> new GameRules(0, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new GameRules(10, 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new GameRules(10, 11, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new GameRules(10, 5, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new GameRules(10, 5, 1, -1));
        assertThrows(IllegalArgumentException.class, () -> new GameEngine(null, GameRules.defaults()));
        assertThrows(IllegalArgumentException.class,
                () -> new GameEngine(MapLoader.parse("SE"), null));
    }

    @Test
    void movesCostEnergyButBlockedMovesDoNot() {
        GameEngine e = engine("S.E", 10, 5, 1, 3);
        assertEquals(5, e.energy());
        assertEquals(MoveResult.BLOCKED, e.tryMove(Direction.UP));
        assertEquals(5, e.energy());
        e.tryMove(Direction.RIGHT);
        assertEquals(4, e.energy());
    }

    @Test
    void foodRestoresEnergyAndIsEatenOnlyOnce() {
        GameEngine e = engine("SFE", 10, 5, 1, 3);
        assertTrue(e.hasFood(p(1, 0)));
        e.tryMove(Direction.RIGHT);            // 5 - 1 + 3
        assertEquals(7, e.energy());
        assertEquals(1, e.foodEaten());
        assertFalse(e.hasFood(p(1, 0)));
        assertTrue(e.consumedFood().contains(p(1, 0)));
        e.tryMove(Direction.LEFT);             // back on start: 6
        assertEquals(6, e.energy());
        e.tryMove(Direction.RIGHT);            // food already eaten: just -1
        assertEquals(5, e.energy());
        assertEquals(1, e.foodEaten());
    }

    @Test
    void energyIsCappedAtMax() {
        GameEngine e = engine("SFE", 6, 6, 1, 10);
        e.tryMove(Direction.RIGHT);
        assertEquals(6, e.energy());
    }

    @Test
    void runningOutOfEnergyAwayFromExitLoses() {
        GameEngine e = engine("S..E", 5, 2, 1, 3);
        e.tryMove(Direction.RIGHT);
        assertEquals(GameStatus.PLAYING, e.status());
        e.tryMove(Direction.RIGHT);
        assertEquals(0, e.energy());
        assertEquals(GameStatus.LOST, e.status());
        assertEquals(MoveResult.GAME_OVER, e.tryMove(Direction.RIGHT));
        assertEquals(2, e.moves());
        assertEquals(p(2, 0), e.player());
    }

    @Test
    void reachingExitWithZeroEnergyStillWins() {
        GameEngine e = engine("S.E", 5, 2, 1, 3);
        e.tryMove(Direction.RIGHT);
        e.tryMove(Direction.RIGHT);
        assertEquals(0, e.energy());
        assertEquals(GameStatus.WON, e.status());
    }

    @Test
    void foodEatenOnTheSameMoveSavesFromDeath() {
        GameEngine e = engine("SFE", 10, 1, 1, 2);
        e.tryMove(Direction.RIGHT);            // 1 - 1 = 0, then +2 from food
        assertEquals(2, e.energy());
        assertEquals(GameStatus.PLAYING, e.status());
        e.tryMove(Direction.RIGHT);
        assertEquals(GameStatus.WON, e.status());
        assertEquals(1, e.energy());
    }

    @Test
    void resetRestoresEnergyAndFood() {
        GameEngine e = engine("SFE", 10, 5, 1, 3);
        e.tryMove(Direction.RIGHT);
        e.tryMove(Direction.RIGHT);
        e.reset();
        assertEquals(5, e.energy());
        assertEquals(0, e.foodEaten());
        assertTrue(e.hasFood(p(1, 0)));
        assertEquals(GameStatus.PLAYING, e.status());
        assertEquals(0, e.moves());
    }

    @Test
    void copyIsIndependent() {
        GameEngine a = engine("SFE", 10, 5, 1, 3);
        GameEngine b = a.copy();
        b.tryMove(Direction.RIGHT);
        assertEquals(5, a.energy());
        assertEquals(0, a.foodEaten());
        assertEquals(p(0, 0), a.player());
        assertEquals(7, b.energy());
    }

    @Test
    void previewPredictsWithoutChangingTheGame() {
        GameEngine e = engine("SFE", 10, 5, 1, 3);
        PathPreview win = e.preview(List.of(p(0, 0), p(1, 0), p(2, 0)));
        assertEquals(GameStatus.WON, win.status());
        assertEquals(2, win.movesMade());
        assertEquals(6, win.energyLeft());          // 5-1+3-1
        assertEquals(p(0, 0), e.player());
        assertEquals(5, e.energy());
        assertEquals(0, e.moves());

        GameEngine low = engine("S..E", 5, 2, 1, 3);
        PathPreview lose = low.preview(List.of(p(0, 0), p(1, 0), p(2, 0), p(3, 0)));
        assertEquals(GameStatus.LOST, lose.status());
        assertEquals(2, lose.movesMade());
        assertEquals(0, lose.energyLeft());
    }

    @Test
    void previewRejectsPathNotStartingAtPlayer() {
        GameEngine e = engine("SFE", 10, 5, 1, 3);
        assertThrows(IllegalArgumentException.class, () -> e.preview(List.of(p(1, 0), p(2, 0))));
        assertThrows(IllegalArgumentException.class, () -> e.preview(List.of()));
    }

    /** Level 1 numbers behind the default rules: shortest path = 40 moves, one food at move 24. */
    @Test
    void level1ShortestPathJustSurvivesWithDefaultRules() {
        GameMap level1 = MapLoader.loadResource("/maps/level1.txt");
        List<Position> path = new BreadthFirstSearch().search(GridSearchProblem.forMap(level1)).path();
        assertEquals(40, path.size() - 1);

        PathPreview ok = new GameEngine(level1).preview(path);
        assertEquals(GameStatus.WON, ok.status());
        assertEquals(40, ok.movesMade());
        assertEquals(0, ok.energyLeft());

        // One point less starting energy and the same shortest path is no longer survivable.
        PathPreview tooLow = new GameEngine(level1, new GameRules(40, 29, 1, 10)).preview(path);
        assertEquals(GameStatus.LOST, tooLow.status());
        assertEquals(39, tooLow.movesMade());
        assertEquals(0, tooLow.energyLeft());

        // A* returns a path of the same length with the same fate (its path may differ cell by cell).
        List<Position> aPath = new AStarSearch().search(GridSearchProblem.forMap(level1)).path();
        assertEquals(GameStatus.WON, new GameEngine(level1).preview(aPath).status());
    }
}
