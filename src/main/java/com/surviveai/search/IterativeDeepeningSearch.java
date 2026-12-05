package com.surviveai.search;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Iterative Deepening Search: a depth-limited depth-first search repeated with limit 0, 1, 2, ... until the goal is
 * reached. Every iteration starts again from the start with empty bookkeeping.
 * Complete on finite graphs. Optimal (fewest moves) with unit step cost: the first limit that reaches the goal is the
 * length of a shortest path.
 * Cycle handling: within ONE iteration a state is expanded again only if it is reached by a strictly shorter route
 * than before, so an earlier, deeper visit never blocks a shallower path. It gives up when an iteration cut nothing
 * off, which means a deeper limit could not reach any new state.
 * Cells are expanded many times (every expansion is counted, over all limits): the price of keeping a depth-first
 * stack while still finding a shortest path.
 * Goal test happens when a node is expanded, the same rule used by all algorithms in this project.
 * Neighbors are pushed in reverse so they are expanded in the project's order (UP, RIGHT, DOWN, LEFT).
 */
public final class IterativeDeepeningSearch implements SearchAlgorithm {

    private record Entry<S>(SearchNode<S> node, int depth) {}

    @Override
    public String name() {
        return "IDS";
    }

    @Override
    public boolean guaranteesShortestPath() {
        return true;
    }

    @Override
    public <S> SearchResult<S> search(SearchProblem<S> problem, boolean recordSteps) {
        long t0 = System.nanoTime();
        StepLog<S> log = new StepLog<>(recordSteps);
        List<S> explored = new ArrayList<>();

        S start = problem.start();
        if (!problem.isTraversable(start)) {
            return SearchResult.notFound(explored, log.steps(), System.nanoTime() - t0);
        }

        for (int limit = 0; ; limit++) {
            if (limit > 0) {
                log.newIteration(start);
            }
            Deque<Entry<S>> stack = new ArrayDeque<>();      // LIFO
            Map<S, Integer> expandedAt = new HashMap<>();    // shallowest depth each state was expanded at
            Set<S> beyond = new HashSet<>();                 // successors the limit did not allow
            stack.push(new Entry<>(new SearchNode<>(start, null), 0));
            log.frontierAdd(start);

            while (!stack.isEmpty()) {
                Entry<S> entry = stack.pop();
                S state = entry.node().state();
                int depth = entry.depth();
                if (expandedAt.getOrDefault(state, Integer.MAX_VALUE) <= depth) {
                    continue;                                // already expanded at least this close to the start
                }
                expandedAt.put(state, depth);
                explored.add(state);
                log.expand(state);
                if (problem.isGoal(state)) {
                    return SearchResult.success(entry.node().path(), explored, log.steps(), System.nanoTime() - t0);
                }
                List<S> next = problem.neighbors(state);
                if (depth == limit) {
                    beyond.addAll(next);                     // cut off here
                    continue;
                }
                for (int i = next.size() - 1; i >= 0; i--) {
                    S s = next.get(i);
                    if (expandedAt.getOrDefault(s, Integer.MAX_VALUE) > depth + 1) {
                        stack.push(new Entry<>(new SearchNode<>(s, entry.node()), depth + 1));
                        log.frontierAdd(s);
                    }
                }
            }
            beyond.removeAll(expandedAt.keySet());
            if (beyond.isEmpty()) {
                return SearchResult.notFound(explored, log.steps(), System.nanoTime() - t0);
            }
        }
    }
}
