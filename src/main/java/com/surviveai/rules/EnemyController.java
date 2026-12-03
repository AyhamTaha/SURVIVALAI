package com.surviveai.rules;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.AStarSearch;
import com.surviveai.search.GridSearchProblem;

/**
 * The red monster. Fully deterministic and turn based: it reacts once after every successful player move, and on
 * every second one it takes a single step along a shortest path (A*) to where the player is now. Touching it costs
 * energy and stuns it for a few turns. It does not predict where the player is going.
 */
public final class EnemyController {

    public static final int DAMAGE = 15;
    public static final int STUN_TURNS = 3;
    public static final int MOVE_EVERY = 2;

    public enum Event { NONE, WAITED, MOVED, HIT, STUNNED }

    private final GameEngine engine;
    private final Position spawn;
    private Position position;
    private int stun;
    private int turns;

    public EnemyController(GameEngine engine, Position spawn) {
        if (engine == null || !engine.map().isWalkable(spawn)) {
            throw new IllegalArgumentException("the enemy needs a game and a walkable start cell");
        }
        this.engine = engine;
        this.spawn = spawn;
        reset();
    }

    public Position position() {
        return position;
    }

    public int stunTurns() {
        return stun;
    }

    public void reset() {
        position = spawn;
        stun = 0;
        turns = 0;
    }

    /** Call after each successful player move. */
    public Event afterPlayerMove() {
        if (engine.status() != GameStatus.PLAYING) {
            return Event.NONE;
        }
        if (position.equals(engine.player())) {
            return hit();
        }
        if (stun > 0) {
            stun--;
            return Event.STUNNED;
        }
        if (++turns % MOVE_EVERY != 0) {
            return Event.WAITED;
        }
        GameMap map = engine.map();
        var chase = new AStarSearch().search(new GridSearchProblem(map, position, engine.player()));
        if (!chase.found() || chase.path().size() < 2) {
            return Event.WAITED;
        }
        position = chase.path().get(1);
        return position.equals(engine.player()) ? hit() : Event.MOVED;
    }

    private Event hit() {
        engine.damage(DAMAGE);
        stun = STUN_TURNS;
        turns = 0;
        return Event.HIT;
    }
}
