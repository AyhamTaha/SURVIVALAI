package com.surviveai.search;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * A* Search: expands the frontier node with the smallest f(n) = g(n) + h(n), where g is the cost
 * paid so far and h the heuristic estimate of the cost still to go.
 * Complete, and optimal when h is admissible (never overestimates) - Manhattan distance is admissible
 * and consistent on this grid. With a consistent h a state is never expanded twice.
 * Data structures: priority queue ordered by f, and a map of the best g found per state.
 * A queue entry whose g is worse than the best known g for its state is stale and skipped.
 * Ties in f are broken by insertion order. Time O(V log V) on a grid.
 */
public final class AStarSearch implements SearchAlgorithm {

    @Override
    public String name() {
        return "A*";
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

        PriorityQueue<QueueEntry<S>> frontier = new PriorityQueue<>(); // min f first
        Map<S, Integer> bestG = new HashMap<>();
        long seq = 0;
        bestG.put(start, 0);
        frontier.add(new QueueEntry<>(new SearchNode<>(start, null), 0, problem.heuristic(start), seq++));
        log.frontierAdd(start);

        while (!frontier.isEmpty()) {
            QueueEntry<S> entry = frontier.poll();
            SearchNode<S> node = entry.node();
            if (entry.g() > bestG.get(node.state())) {
                continue; // a cheaper route to this state was found after this entry was queued
            }
            explored.add(node.state());
            log.expand(node.state());
            if (problem.isGoal(node.state())) {
                return SearchResult.success(node.path(), explored, log.steps(), System.nanoTime() - t0);
            }
            for (S next : problem.neighbors(node.state())) {
                int g = entry.g() + problem.stepCost(node.state(), next);
                Integer known = bestG.get(next);
                if (known == null || g < known) {
                    bestG.put(next, g);
                    frontier.add(new QueueEntry<>(new SearchNode<>(next, node), g, g + problem.heuristic(next), seq++));
                    log.frontierAdd(next);
                }
            }
        }
        return SearchResult.notFound(explored, log.steps(), System.nanoTime() - t0);
    }
}
