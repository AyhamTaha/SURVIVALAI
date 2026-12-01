package com.surviveai.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.surviveai.map.MapLoader;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import org.junit.jupiter.api.Test;

class GameEngineTest {

    private static GameMap smallMap() {
        return MapLoader.parse("""
                #####
                #S.E#
                #.#.#
                #...#
                #####
                """);
    }

    @Test
    void startsOnStartCellPlaying() {
        GameEngine e = new GameEngine(smallMap());
        assertEquals(new Position(1, 1), e.player());
        assertEquals(0, e.moves());
        assertEquals(GameStatus.PLAYING, e.status());
    }

    @Test
    void movesOntoFloorAndCountsMoves() {
        GameEngine e = new GameEngine(smallMap());
        assertEquals(MoveResult.MOVED, e.tryMove(Direction.RIGHT));
        assertEquals(new Position(2, 1), e.player());
        assertEquals(MoveResult.MOVED, e.tryMove(Direction.LEFT));
        assertEquals(new Position(1, 1), e.player());
        assertEquals(2, e.moves());
    }

    @Test
    void wallBlocksMoveWithoutCounting() {
        GameEngine e = new GameEngine(smallMap());
        assertEquals(MoveResult.BLOCKED, e.tryMove(Direction.UP));   // wall above start
        assertEquals(MoveResult.BLOCKED, e.tryMove(Direction.LEFT)); // wall left of start
        assertEquals(new Position(1, 1), e.player());
        assertEquals(0, e.moves());
    }

    @Test
    void mapEdgeBlocksMove() {
        // A map with no surrounding walls: moving off the grid must be blocked, not crash.
        GameEngine e = new GameEngine(MapLoader.parse("SE"));
        assertEquals(MoveResult.BLOCKED, e.tryMove(Direction.UP));
        assertEquals(MoveResult.BLOCKED, e.tryMove(Direction.DOWN));
        assertEquals(MoveResult.BLOCKED, e.tryMove(Direction.LEFT));
        assertEquals(new Position(0, 0), e.player());
    }

    @Test
    void reachingExitWinsAndFurtherMovesAreIgnored() {
        GameEngine e = new GameEngine(smallMap());
        e.tryMove(Direction.RIGHT);
        e.tryMove(Direction.RIGHT); // now on exit (3,1)
        assertEquals(GameStatus.WON, e.status());
        assertEquals(2, e.moves());
        assertEquals(MoveResult.GAME_OVER, e.tryMove(Direction.DOWN));
        assertEquals(new Position(3, 1), e.player());
        assertEquals(2, e.moves());
    }

    @Test
    void resetRestoresInitialState() {
        GameEngine e = new GameEngine(smallMap());
        e.tryMove(Direction.RIGHT);
        e.tryMove(Direction.RIGHT);
        e.reset();
        assertEquals(new Position(1, 1), e.player());
        assertEquals(0, e.moves());
        assertEquals(GameStatus.PLAYING, e.status());
        assertEquals(MoveResult.MOVED, e.tryMove(Direction.DOWN));
    }

    @Test
    void rejectsNullMap() {
        assertThrows(IllegalArgumentException.class, () -> new GameEngine(null));
    }

    @Test
    void walkingTheDetourReachesExit() {
        GameEngine e = new GameEngine(smallMap());
        for (Direction d : new Direction[] {Direction.DOWN, Direction.DOWN, Direction.RIGHT,
                Direction.RIGHT, Direction.UP, Direction.UP}) {
            assertEquals(MoveResult.MOVED, e.tryMove(d));
        }
        assertEquals(GameStatus.WON, e.status());
        assertEquals(6, e.moves());
    }
}
