package com.surviveai.search;

/**
 * One event in a search, recorded so the UI can replay it later (Milestone 6).
 * FRONTIER_ADD: the state was put on the frontier. EXPAND: it was taken off and expanded. NEW_ITERATION (iterative
 * deepening only): frontier and visited states are forgotten and the search starts again from this state.
 */
public record SearchStep<S>(Type type, S state) {
    public enum Type { FRONTIER_ADD, EXPAND, NEW_ITERATION }
}
