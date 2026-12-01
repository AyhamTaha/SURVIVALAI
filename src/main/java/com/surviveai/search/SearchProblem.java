package com.surviveai.search;

import java.util.List;

/**
 * What a search algorithm needs to know about a problem, independent of grids or JavaFX.
 * Every algorithm sees the same problem through this interface, which keeps comparisons fair.
 *
 * @param <S> the state type (a grid {@code Position} in this project)
 */
public interface SearchProblem<S> {

    S start();

    boolean isGoal(S state);

    /** Successor states in a FIXED, deterministic order (project rule: UP, RIGHT, DOWN, LEFT). */
    List<S> neighbors(S state);

    /** False if the state cannot be occupied (wall, outside the map). A non-traversable start means "no solution". */
    boolean isTraversable(S state);

    /**
     * Heuristic estimate h(state) of the remaining cost to the goal; used by Greedy Best-First and A*.
     * Default 0 means "no information" (uninformed). Must never be negative.
     */
    default int heuristic(S state) {
        return 0;
    }

    /** Cost of one move. Uniform 1 in this project; used by cost-aware algorithms (A*). */
    default int stepCost(S from, S to) {
        return 1;
    }
}
