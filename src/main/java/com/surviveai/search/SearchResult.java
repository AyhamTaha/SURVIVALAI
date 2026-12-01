package com.surviveai.search;

import java.util.List;

/**
 * Outcome of one search run.
 *
 * @param found        whether the goal was reached
 * @param path         states from start to goal inclusive; empty when not found
 * @param explored     states in the order they were expanded (removed from the frontier), goal included
 * @param steps        recorded frontier/expand events; empty unless recording was requested
 * @param elapsedNanos wall-clock time of the run measured with System.nanoTime()
 */
public record SearchResult<S>(boolean found, List<S> path, List<S> explored,
                              List<SearchStep<S>> steps, long elapsedNanos) {

    public SearchResult {
        path = List.copyOf(path);
        explored = List.copyOf(explored);
        steps = List.copyOf(steps);
    }

    /** Nodes expanded = nodes removed from the frontier and processed (including the goal). */
    public int nodesExpanded() {
        return explored.size();
    }

    /** Number of moves on the path (equals path cost with unit step cost); -1 when no path was found. */
    public int pathLength() {
        return found ? path.size() - 1 : -1;
    }

    static <S> SearchResult<S> success(List<S> path, List<S> explored, List<SearchStep<S>> steps, long nanos) {
        return new SearchResult<>(true, path, explored, steps, nanos);
    }

    static <S> SearchResult<S> notFound(List<S> explored, List<SearchStep<S>> steps, long nanos) {
        return new SearchResult<>(false, List.of(), explored, steps, nanos);
    }
}
