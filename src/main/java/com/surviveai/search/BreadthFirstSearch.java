package com.surviveai.search;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Breadth-First Search: expands the oldest frontier node first (FIFO queue), so it explores
 * the graph in layers of equal distance from the start.
 * Complete on finite graphs. Optimal (fewest moves) because every step costs 1.
 * Time and space O(V + E) on a grid: every cell is queued at most once.
 * Goal test happens when a node is expanded, the same rule used by all algorithms in this project.
 */
public final class BreadthFirstSearch implements SearchAlgorithm {

    @Override
    public String name() {
        return "BFS";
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

        Deque<SearchNode<S>> frontier = new ArrayDeque<>(); // FIFO queue
        Set<S> discovered = new HashSet<>();               // queued or already expanded
        frontier.add(new SearchNode<>(start, null));
        discovered.add(start);
        log.frontierAdd(start);

        while (!frontier.isEmpty()) {
            SearchNode<S> node = frontier.poll();
            explored.add(node.state());
            log.expand(node.state());
            if (problem.isGoal(node.state())) {
                return SearchResult.success(node.path(), explored, log.steps(), System.nanoTime() - t0);
            }
            for (S next : problem.neighbors(node.state())) {
                if (discovered.add(next)) {
                    frontier.add(new SearchNode<>(next, node));
                    log.frontierAdd(next);
                }
            }
        }
        return SearchResult.notFound(explored, log.steps(), System.nanoTime() - t0);
    }
}
