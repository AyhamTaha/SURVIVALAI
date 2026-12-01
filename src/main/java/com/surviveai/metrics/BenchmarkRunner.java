package com.surviveai.metrics;

import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchProblem;
import com.surviveai.search.SearchResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Runs every algorithm on the SAME problem and reports nodes expanded, path length and timing.
 *
 * Timing method: recording is off; each algorithm first runs {@code warmupRuns} times (discarded, lets the
 * JIT compile the code), then {@code measuredRuns} times; the reported time is the MEDIAN of the time each
 * run measured internally with System.nanoTime(). Median resists outliers such as garbage collection.
 * Nodes expanded and path length are deterministic and identical on every run.
 * Very small maps finish in microseconds, so absolute times are indicative; the counts are exact.
 */
public final class BenchmarkRunner {

    public static final int DEFAULT_WARMUP_RUNS = 10;
    public static final int DEFAULT_MEASURED_RUNS = 31;

    private final int warmupRuns;
    private final int measuredRuns;

    public BenchmarkRunner() {
        this(DEFAULT_WARMUP_RUNS, DEFAULT_MEASURED_RUNS);
    }

    public BenchmarkRunner(int warmupRuns, int measuredRuns) {
        if (warmupRuns < 0 || measuredRuns < 1) {
            throw new IllegalArgumentException("warmupRuns must be >= 0 and measuredRuns >= 1");
        }
        this.warmupRuns = warmupRuns;
        this.measuredRuns = measuredRuns;
    }

    public <S> ComparisonReport run(SearchProblem<S> problem, List<? extends SearchAlgorithm> algorithms) {
        List<AlgorithmStats> stats = new ArrayList<>();
        for (SearchAlgorithm algo : algorithms) {
            for (int i = 0; i < warmupRuns; i++) {
                algo.search(problem, false);
            }
            long[] times = new long[measuredRuns];
            SearchResult<S> last = null;
            for (int i = 0; i < measuredRuns; i++) {
                last = algo.search(problem, false);
                times[i] = last.elapsedNanos();
            }
            long[] sorted = times.clone();
            Arrays.sort(sorted);
            stats.add(new AlgorithmStats(algo.name(), algo.guaranteesShortestPath(), last.found(),
                    last.nodesExpanded(), last.pathLength(), median(times), sorted[0]));
        }
        return new ComparisonReport(stats, shortestKnown(stats), warmupRuns, measuredRuns);
    }

    /** Median of the values (for an even count, the mean of the two middle values, rounded down). */
    static long median(long[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("no values");
        }
        long[] s = values.clone();
        Arrays.sort(s);
        int n = s.length;
        return n % 2 == 1 ? s[n / 2] : (s[n / 2 - 1] + s[n / 2]) / 2;
    }

    private static int shortestKnown(List<AlgorithmStats> stats) {
        int best = -1;
        for (AlgorithmStats s : stats) {
            if (s.guaranteesShortestPath() && s.found() && (best < 0 || s.pathLength() < best)) {
                best = s.pathLength();
            }
        }
        return best;
    }
}
