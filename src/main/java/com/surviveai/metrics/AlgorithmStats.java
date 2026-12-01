package com.surviveai.metrics;

/**
 * Measured behavior of one algorithm on one problem.
 *
 * @param nodesExpanded deterministic count of expanded cells (identical on every run)
 * @param pathLength    moves on the found path, or -1 if no path
 * @param medianNanos   median search time over the measured runs (recording off)
 * @param minNanos      fastest measured run
 */
public record AlgorithmStats(String name, boolean guaranteesShortestPath, boolean found,
                             int nodesExpanded, int pathLength, long medianNanos, long minNanos) {
}
