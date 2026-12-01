package com.surviveai.search;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import java.util.List;

/** Adapts a {@link GameMap} to {@link SearchProblem}: 4-directional moves, unit cost. */
public final class GridSearchProblem implements SearchProblem<Position> {

    private final GameMap map;
    private final Position start;
    private final Position goal;

    /** start and goal may be any positions (even walls or outside the map): algorithms report "not found". */
    public GridSearchProblem(GameMap map, Position start, Position goal) {
        if (map == null || start == null || goal == null) {
            throw new IllegalArgumentException("map, start and goal must not be null");
        }
        this.map = map;
        this.start = start;
        this.goal = goal;
    }

    /** Convenience: the map's own start and exit. */
    public static GridSearchProblem forMap(GameMap map) {
        return new GridSearchProblem(map, map.start(), map.exit());
    }

    public Position goal() {
        return goal;
    }

    @Override
    public Position start() {
        return start;
    }

    @Override
    public boolean isGoal(Position state) {
        return state.equals(goal);
    }

    @Override
    public List<Position> neighbors(Position state) {
        return map.neighbors(state);
    }

    @Override
    public boolean isTraversable(Position state) {
        return map.isWalkable(state);
    }
}
