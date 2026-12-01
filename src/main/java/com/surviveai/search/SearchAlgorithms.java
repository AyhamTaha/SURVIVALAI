package com.surviveai.search;

import java.util.List;

/** The four algorithms of the project in their fixed presentation order. */
public final class SearchAlgorithms {
    private SearchAlgorithms() {}

    public static List<SearchAlgorithm> all() {
        return List.of(new BreadthFirstSearch(), new DepthFirstSearch(),
                new GreedyBestFirstSearch(), new AStarSearch());
    }
}
