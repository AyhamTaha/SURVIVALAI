package com.surviveai.search;

/**
 * One event in a search, recorded so the UI can replay it later (Milestone 6).
 * FRONTIER_ADD: the state was put on the frontier. EXPAND: it was taken off and expanded.
 */
public record SearchStep<S>(Type type, S state) {
    public enum Type { FRONTIER_ADD, EXPAND }
}
