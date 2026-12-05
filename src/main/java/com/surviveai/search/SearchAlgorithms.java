package com.surviveai.search;

import java.util.List;

/** The algorithms of the project in their fixed presentation order (IDS was added last, so the keys 1-4 stayed). */
public final class SearchAlgorithms {
    private SearchAlgorithms() {}

    public static List<SearchAlgorithm> all() {
        return List.of(new BreadthFirstSearch(), new DepthFirstSearch(),
                new GreedyBestFirstSearch(), new AStarSearch(), new IterativeDeepeningSearch());
    }
}
