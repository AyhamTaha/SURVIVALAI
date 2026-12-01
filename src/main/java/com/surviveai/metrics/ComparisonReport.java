package com.surviveai.metrics;

import java.util.List;

/**
 * Side-by-side results of several algorithms on the same problem.
 *
 * @param shortestKnown shortest path length established by the algorithms that guarantee it (BFS, A*),
 *                      or -1 if none of them found a path
 * @param warmupRuns    discarded runs per algorithm before timing
 * @param measuredRuns  timed runs per algorithm (the median is reported)
 */
public record ComparisonReport(List<AlgorithmStats> stats, int shortestKnown, int warmupRuns, int measuredRuns) {

    public ComparisonReport {
        stats = List.copyOf(stats);
    }

    /** Moves beyond the shortest path, or -1 when not applicable (no path found or no reference). */
    public int extraMoves(AlgorithmStats s) {
        return s.found() && shortestKnown >= 0 ? s.pathLength() - shortestKnown : -1;
    }

    public static String formatNanos(long nanos) {
        return nanos < 1_000_000 ? String.format("%.0f us", nanos / 1000.0) : String.format("%.2f ms", nanos / 1_000_000.0);
    }

    /** Plain-text table, used by the command-line benchmark and handy for the documentation. */
    public String toTable() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s %-6s %6s %6s %9s %11s  %s%n",
                "Algo", "Found", "Path", "Extra", "Expanded", "Median", "Shortest guaranteed"));
        for (AlgorithmStats s : stats) {
            int extra = extraMoves(s);
            sb.append(String.format("%-8s %-6s %6s %6s %9d %11s  %s%n",
                    s.name(), s.found() ? "yes" : "no",
                    s.found() ? String.valueOf(s.pathLength()) : "-",
                    extra >= 0 ? "+" + extra : "-",
                    s.nodesExpanded(), formatNanos(s.medianNanos()),
                    s.guaranteesShortestPath() ? "yes" : "no"));
        }
        sb.append(String.format("(median of %d runs after %d warm-up runs per algorithm)%n", measuredRuns, warmupRuns));
        return sb.toString();
    }
}
