package com.surviveai.search;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Depth-First Search: expands the newest frontier node first (LIFO stack), diving as deep as
 * possible before backing up. Implemented with an explicit stack (no recursion, so large maps
 * cannot overflow the call stack).
 * Complete on finite graphs because expanded states are never expanded again.
 * NOT optimal: the path it returns can be much longer than the shortest one and depends on
 * the neighbor order. Time O(V + E).
 * Neighbors are pushed in reverse so they are expanded in the project's order (UP, RIGHT, DOWN, LEFT).
 */
public final class DepthFirstSearch implements SearchAlgorithm {

    @Override
    public String name() {
        return "DFS";
    }

    @Override
    public boolean guaranteesShortestPath() {
        return false;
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

        Deque<SearchNode<S>> stack = new ArrayDeque<>(); // LIFO
        Set<S> closed = new HashSet<>();                 // already expanded
        stack.push(new SearchNode<>(start, null));
        log.frontierAdd(start);

        while (!stack.isEmpty()) {
            SearchNode<S> node = stack.pop();
            if (!closed.add(node.state())) {
                continue; // stale duplicate pushed earlier
            }
            explored.add(node.state());
            log.expand(node.state());
            if (problem.isGoal(node.state())) {
                return SearchResult.success(node.path(), explored, log.steps(), System.nanoTime() - t0);
            }
            List<S> next = problem.neighbors(node.state());
            for (int i = next.size() - 1; i >= 0; i--) {
                S s = next.get(i);
                if (!closed.contains(s)) {
                    stack.push(new SearchNode<>(s, node));
                    log.frontierAdd(s);
                }
            }
        }
        return SearchResult.notFound(explored, log.steps(), System.nanoTime() - t0);
    }
}
