package com.surviveai.heuristic;

import com.surviveai.model.Position;

/**
 * Manhattan distance |dx| + |dy|. On a 4-directional grid with unit step cost every move changes
 * the distance by exactly 1, so h(a) &lt;= 1 + h(b): the heuristic is consistent and therefore admissible.
 * Walls can only make the real path longer, never shorter, so it never overestimates.
 */
public final class ManhattanHeuristic implements Heuristic<Position> {

    @Override
    public int estimate(Position state, Position goal) {
        return state.manhattanTo(goal);
    }
}
