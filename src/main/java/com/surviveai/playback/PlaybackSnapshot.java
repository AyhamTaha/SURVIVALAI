package com.surviveai.playback;

import java.util.List;
import java.util.Set;

/**
 * Read-only view of a search replay at one moment. The sets are live read-only views of the playback:
 * valid until the playback moves again, so renderers should draw immediately and not keep them.
 *
 * @param explored states expanded so far
 * @param frontier states currently waiting to be expanded (a state queued twice appears once)
 * @param current  the state expanded by the latest step, or null before the first step
 * @param path     final path; non-empty only when the replay is finished and the goal was found
 * @param expanded number of expansions applied so far
 * @param total    total expansions in this search
 */
public record PlaybackSnapshot<S>(Set<S> explored, Set<S> frontier, S current, List<S> path,
                                  int expanded, int total) {
}
