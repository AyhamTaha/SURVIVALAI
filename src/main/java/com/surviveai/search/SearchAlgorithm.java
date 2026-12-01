package com.surviveai.search;

/** Common contract of all four algorithms, so the UI and benchmarks can treat them uniformly. */
public interface SearchAlgorithm {

    String name();

    /** True only if the algorithm is guaranteed to return a shortest path under unit step cost. */
    boolean guaranteesShortestPath();

    /**
     * Runs the search.
     *
     * @param recordSteps if true, frontier/expand events are stored in the result for visualization;
     *                    benchmarks pass false so recording does not distort timing
     */
    <S> SearchResult<S> search(SearchProblem<S> problem, boolean recordSteps);

    default <S> SearchResult<S> search(SearchProblem<S> problem) {
        return search(problem, false);
    }
}
