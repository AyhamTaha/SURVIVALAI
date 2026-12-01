package com.surviveai.rules;

import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;

/**
 * Deterministic game rules for one run on one map: movement, collision, win condition.
 * No JavaFX and no randomness, so every behavior is unit-testable. The same engine will
 * later be driven either by keyboard input (manual mode) or by a search path (AI mode).
 */
public final class GameEngine {

    private final GameMap map;
    private Position player;
    private int moves;
    private GameStatus status;

    public GameEngine(GameMap map) {
        if (map == null) {
            throw new IllegalArgumentException("map must not be null");
        }
        this.map = map;
        reset();
    }

    public GameMap map() {
        return map;
    }

    public Position player() {
        return player;
    }

    /** Number of successful moves since the last reset (blocked attempts are not counted). */
    public int moves() {
        return moves;
    }

    public GameStatus status() {
        return status;
    }

    /** Attempts to move one cell in direction d. Walls and map edges block the move. */
    public MoveResult tryMove(Direction d) {
        if (status != GameStatus.PLAYING) {
            return MoveResult.GAME_OVER;
        }
        Position target = player.move(d);
        if (!map.isWalkable(target)) {
            return MoveResult.BLOCKED;
        }
        player = target;
        moves++;
        if (player.equals(map.exit())) {
            status = GameStatus.WON;
        }
        return MoveResult.MOVED;
    }

    /** Puts the player back on the start cell and clears counters. */
    public void reset() {
        player = map.start();
        moves = 0;
        status = GameStatus.PLAYING;
    }
}
