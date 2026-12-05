package com.surviveai.playback;

import com.surviveai.search.SearchResult;
import com.surviveai.search.SearchStep;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Replays a recorded search one EXPANSION at a time (run / step / step back / reset).
 * Pure Java: no JavaFX and no timers, so it is fully unit-testable; the UI decides when to call step().
 *
 * Position p means "the first p expansions have been applied". Position 0 shows only the start on the
 * frontier. One step applies one EXPAND event plus the frontier additions that followed it. Iterative deepening marks
 * each new depth limit; the step that begins it first clears the picture.
 */
public final class SearchPlayback<S> {

    /** A replay with more expansions than this is played faster, so watching it takes no longer. */
    public static final int LONG_REPLAY = 400;

    private boolean iterative;
    private final SearchResult<S> result;
    private final List<List<SearchStep<S>>> groups = new ArrayList<>(); // [0] = initial adds, [k] = k-th expansion
    private final Set<S> explored = new LinkedHashSet<>();
    private final Set<S> frontier = new LinkedHashSet<>();
    private final Set<S> exploredView = Collections.unmodifiableSet(explored);
    private final Set<S> frontierView = Collections.unmodifiableSet(frontier);
    private S current;
    private int position;

    public SearchPlayback(SearchResult<S> result) {
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }
        if (result.steps().isEmpty() && !result.explored().isEmpty()) {
            throw new IllegalArgumentException("search must be run with recordSteps=true to be replayed");
        }
        this.result = result;
        groups.add(new ArrayList<>());
        List<SearchStep<S>> restart = null;                // a new iteration waiting for its first expansion
        for (SearchStep<S> s : result.steps()) {
            if (s.type() == SearchStep.Type.NEW_ITERATION) {
                iterative = true;
                restart = new ArrayList<>(List.of(s));
                continue;
            }
            if (s.type() == SearchStep.Type.EXPAND) {
                groups.add(restart == null ? new ArrayList<>() : restart);
                restart = null;
            }
            (restart == null ? groups.get(groups.size() - 1) : restart).add(s);
        }
        applyGroup(0);
    }

    public SearchResult<S> result() {
        return result;
    }

    /** Expansions applied so far (0..total). */
    public int position() {
        return position;
    }

    public int total() {
        return groups.size() - 1;
    }

    /**
     * How many times faster than the chosen speed an automatic replay should run: 1 except for the very long
     * replays of iterative deepening.
     */
    public double pace() {
        return iterative ? Math.max(1.0, (double) total() / LONG_REPLAY) : 1.0;
    }

    public boolean isFinished() {
        return position == total();
    }

    /** Applies the next expansion; does nothing when already finished. */
    public void step() {
        if (position < total()) {
            position++;
            applyGroup(position);
        }
    }

    /** Undoes the last expansion; does nothing at position 0. */
    public void stepBack() {
        if (position > 0) {
            seek(position - 1);
        }
    }

    public void reset() {
        seek(0);
    }

    /** Jumps to the state after n expansions (clamped to 0..total). */
    public void seek(int n) {
        int target = Math.max(0, Math.min(n, total()));
        if (target < position) {
            explored.clear();
            frontier.clear();
            current = null;
            position = 0;
            applyGroup(0);
        }
        while (position < target) {
            position++;
            applyGroup(position);
        }
    }

    public PlaybackSnapshot<S> snapshot() {
        List<S> path = isFinished() && result.found() ? result.path() : List.of();
        return new PlaybackSnapshot<>(exploredView, frontierView, current, path, position, total());
    }

    private void applyGroup(int index) {
        for (SearchStep<S> s : groups.get(index)) {
            if (s.type() == SearchStep.Type.NEW_ITERATION) {
                explored.clear();
                frontier.clear();
                current = null;
            } else if (s.type() == SearchStep.Type.FRONTIER_ADD) {
                frontier.add(s.state());
            } else {
                frontier.remove(s.state());
                explored.add(s.state());
                current = s.state();
            }
        }
    }
}
