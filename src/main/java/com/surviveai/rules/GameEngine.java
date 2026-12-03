package com.surviveai.rules;

import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Deterministic game rules for one run on one map: movement, collision, energy, food, win and lose.
 * No JavaFX and no randomness, so every behavior is unit-testable. The same engine is driven by
 * keyboard input (manual mode) or by a search path (AI mode).
 *
 * Order of events for one successful move: move, pay moveCost, eat food on the new cell (once per
 * food item, capped at maxEnergy), then check the outcome: reaching the exit WINS (even with 0 energy
 * left), otherwise energy &lt;= 0 LOSES. Food eaten on the same move therefore can save the player.
 */
public final class GameEngine {

    private final GameMap map;
    private final GameRules rules;
    private final Set<Position> eaten = new HashSet<>();
    private final Set<Position> eatenView = Collections.unmodifiableSet(eaten);
    private Position player;
    private int moves;
    private int energy;
    private GameStatus status;

    public GameEngine(GameMap map) {
        this(map, GameRules.defaults());
    }

    public GameEngine(GameMap map, GameRules rules) {
        if (map == null || rules == null) {
            throw new IllegalArgumentException("map and rules must not be null");
        }
        this.map = map;
        this.rules = rules;
        reset();
    }

    private GameEngine(GameEngine other) {
        this.map = other.map;
        this.rules = other.rules;
        this.eaten.addAll(other.eaten);
        this.player = other.player;
        this.moves = other.moves;
        this.energy = other.energy;
        this.status = other.status;
    }

    public GameMap map() {
        return map;
    }

    public GameRules rules() {
        return rules;
    }

    public Position player() {
        return player;
    }

    /** Number of successful moves since the last reset (blocked attempts are not counted). */
    public int moves() {
        return moves;
    }

    public int energy() {
        return energy;
    }

    public int maxEnergy() {
        return rules.maxEnergy();
    }

    public GameStatus status() {
        return status;
    }

    /** Food items eaten so far this run. */
    public int foodEaten() {
        return eaten.size();
    }

    /** Read-only view of the cells whose food has been eaten (renderers draw these as plain floor). */
    public Set<Position> consumedFood() {
        return eatenView;
    }

    /** True if there is still an uneaten food item on p. */
    public boolean hasFood(Position p) {
        return map.inBounds(p) && map.tileAt(p) == TileType.FOOD && !eaten.contains(p);
    }

    /** Attempts to move one cell in direction d. Walls and map edges block the move (no energy spent). */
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
        energy -= rules.moveCost();
        if (map.tileAt(target) == TileType.FOOD && eaten.add(target)) {
            energy = Math.min(rules.maxEnergy(), energy + rules.foodRestore());
        }
        if (target.equals(map.exit())) {
            status = GameStatus.WON;
        } else if (energy <= 0) {
            status = GameStatus.LOST;
        }
        return MoveResult.MOVED;
    }

    /** Takes energy away from outside a move (the monster's bite); at zero the run is lost. Ignored once the game is over. */
    public void damage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("damage must not be negative");
        }
        if (status != GameStatus.PLAYING) {
            return;
        }
        energy -= amount;
        if (energy <= 0) {
            status = GameStatus.LOST;
        }
    }

    /** Puts the player back on the start cell, refills energy, restores all food, clears counters. */
    public void reset() {
        player = map.start();
        moves = 0;
        energy = rules.startEnergy();
        eaten.clear();
        status = GameStatus.PLAYING;
    }

    /** An independent copy of the current state (used to predict outcomes without touching the real game). */
    public GameEngine copy() {
        return new GameEngine(this);
    }

    /**
     * Predicts what happens if the player follows {@code path} from the current cell, without changing
     * this game. The path must start at the current player position.
     */
    public PathPreview preview(List<Position> path) {
        if (path.isEmpty() || !path.get(0).equals(player)) {
            throw new IllegalArgumentException("path must start at the player's current position");
        }
        GameEngine sim = copy();
        int startMoves = sim.moves;
        for (int i = 1; i < path.size(); i++) {
            Direction d = Direction.between(sim.player, path.get(i));
            if (d == null || sim.tryMove(d) != MoveResult.MOVED) {
                break;
            }
        }
        return new PathPreview(sim.status, sim.moves - startMoves, sim.energy);
    }
}
