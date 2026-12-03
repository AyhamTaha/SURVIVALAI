package com.surviveai.playback;

import com.surviveai.model.Position;
import com.surviveai.search.SearchProblem;
import com.surviveai.search.SearchResult;
import com.surviveai.search.SearchStep;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Explains a recorded search in plain sentences with the real numbers. The search classes are not changed: the
 * parent of each cell (and so g, the moves from the start) is derived from the recorded events — a cell added to
 * the frontier right after cell p was expanded was reached through p. When a cell is added more than once before it
 * is expanded, the addition that counts is the one the algorithm really takes from its frontier: the latest for DFS
 * (top of the stack) and A* (it adds again only for a cheaper route), the earliest for Greedy (same h every time, ties
 * go to the older entry). BFS adds each cell once. h comes from the problem's heuristic.
 */
public final class SearchNarrator {

    private final SearchResult<Position> recorded;
    private final SearchProblem<Position> problem;
    private final String name;
    private final Map<Position, Position> parent = new HashMap<>();
    private final Set<Position> known = new HashSet<>();

    public SearchNarrator(SearchResult<Position> recorded, SearchProblem<Position> problem, String algorithmName) {
        this.recorded = recorded;
        this.problem = problem;
        this.name = algorithmName;
        Set<Position> expanded = new HashSet<>();
        // Greedy queues a cell again for every neighbour, all with the same h, and the oldest of those entries wins.
        boolean firstAdditionWins = algorithmName.equals("Greedy");
        Position from = null;
        for (SearchStep<Position> step : recorded.steps()) {
            Position s = step.state();
            if (step.type() == SearchStep.Type.EXPAND) {
                expanded.add(s);
                from = s;
            } else {
                known.add(s);
                if (from != null && !expanded.contains(s) && !s.equals(problem.start())) {
                    if (firstAdditionWins) {
                        parent.putIfAbsent(s, from);
                    } else {
                        parent.put(s, from);
                    }
                }
            }
        }
    }

    /** Moves from the start to p along the route the search found to it; -1 if the search never saw p. */
    public int g(Position p) {
        if (!known.contains(p)) {
            return -1;
        }
        int moves = 0;
        for (Position at = p; parent.containsKey(at); at = parent.get(at)) {
            moves++;
        }
        return moves;
    }

    /** The route to the exit rebuilt from the events; empty if the exit was not reached. */
    public List<Position> derivedPath() {
        if (!recorded.found()) {
            return List.of();
        }
        List<Position> path = new ArrayList<>();
        for (Position at = recorded.explored().get(recorded.explored().size() - 1); at != null; at = parent.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    /**
     * @param expansion 0 for the opening line, 1..total for that expansion, total + 1 for the outcome
     * @param waiting   cells on the frontier after the expansion
     */
    public String narrate(int expansion, int waiting) {
        if (expansion <= 0) {
            return "Starting " + name + " at " + at(problem.start()) + ". Looking for the exit.";
        }
        if (expansion > recorded.explored().size()) {
            return outcome();
        }
        Position p = recorded.explored().get(expansion - 1);
        int g = g(p), h = problem.heuristic(p);
        return switch (name) {
            case "BFS" -> "BFS takes the oldest cell in its queue: " + at(p) + ", " + g + " moves from the start. " + waiting + " cells waiting.";
            case "DFS" -> "DFS dives from the newest cell on its stack: " + at(p) + ", depth " + g + ". " + waiting + " cells waiting.";
            case "Greedy" -> "Greedy picks the cell that looks closest: " + at(p) + ", h = " + h + ". It ignores the " + g + " moves already paid.";
            default -> "A* expands " + at(p) + ": f = g " + g + " + h " + h + " = " + (g + h) + ", the lowest on its frontier. " + waiting + " cells waiting.";
        };
    }

    private String outcome() {
        if (!recorded.found()) {
            return "No path to the exit. I explored " + recorded.nodesExpanded() + " cells.";
        }
        boolean shortest = name.equals("BFS") || name.equals("A*");
        return "Path found: " + recorded.pathLength() + " moves after expanding " + recorded.nodesExpanded() + " cells."
                + (shortest ? " It is a shortest path." : " It is not guaranteed to be the shortest.");
    }

    private static String at(Position p) {
        return "(" + p.x() + "," + p.y() + ")";
    }
}
