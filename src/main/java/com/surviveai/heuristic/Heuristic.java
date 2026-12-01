package com.surviveai.heuristic;

/**
 * Estimates the remaining cost from a state to the goal.
 * Admissible = never overestimates the true cost. Consistent = h(a) &lt;= stepCost(a,b) + h(b)
 * for every move a -> b (implies admissible when h(goal) = 0).
 */
@FunctionalInterface
public interface Heuristic<S> {
    int estimate(S state, S goal);
}
