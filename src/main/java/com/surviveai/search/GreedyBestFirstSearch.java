package com.surviveai.search;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Greedy Best-First Search: always expands the frontier node with the smallest heuristic value
 * h(n), i.e. the one that LOOKS closest to the goal. It ignores the cost already paid (g).
 * Usually expands few nodes, but it can be led into dead ends and then returns a path that is
 * longer than the shortest one: NOT optimal. Complete on finite graphs because expanded states
 * are never expanded again. Time O(V log V) on a grid (priority queue).
 * Ties in h are broken by insertion order.
 */
public final class GreedyBestFirstSearch implements SearchAlgorithm {

    @Override
    public String name() {
        return "Greedy";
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

        PriorityQueue<QueueEntry<S>> frontier = new PriorityQueue<>(); // min h first
        Set<S> closed = new HashSet<>();
        long seq = 0;
        frontier.add(new QueueEntry<>(new SearchNode<>(start, null), 0, problem.heuristic(start), seq++));
        log.frontierAdd(start);

        while (!frontier.isEmpty()) {
            SearchNode<S> node = frontier.poll().node();
            if (!closed.add(node.state())) {
                continue; // stale duplicate
            }
            explored.add(node.state());
            log.expand(node.state());
            if (problem.isGoal(node.state())) {
                return SearchResult.success(node.path(), explored, log.steps(), System.nanoTime() - t0);
            }
            for (S next : problem.neighbors(node.state())) {
                if (!closed.contains(next)) {
                    frontier.add(new QueueEntry<>(new SearchNode<>(next, node), 0, problem.heuristic(next), seq++));
                    log.frontierAdd(next);
                }
            }
        }
        return SearchResult.notFound(explored, log.steps(), System.nanoTime() - t0);
    }
}
