package com.surviveai.search;

import java.util.ArrayList;
import java.util.List;

/** Collects {@link SearchStep}s, or does nothing when recording is disabled. */
final class StepLog<S> {

    private final boolean enabled;
    private final List<SearchStep<S>> steps = new ArrayList<>();

    StepLog(boolean enabled) {
        this.enabled = enabled;
    }

    void frontierAdd(S state) {
        if (enabled) {
            steps.add(new SearchStep<>(SearchStep.Type.FRONTIER_ADD, state));
        }
    }

    void expand(S state) {
        if (enabled) {
            steps.add(new SearchStep<>(SearchStep.Type.EXPAND, state));
        }
    }

    void newIteration(S start) {
        if (enabled) {
            steps.add(new SearchStep<>(SearchStep.Type.NEW_ITERATION, start));
        }
    }

    List<SearchStep<S>> steps() {
        return steps;
    }
}
