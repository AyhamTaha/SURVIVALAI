package com.surviveai.playback;

import com.surviveai.model.Position;
import com.surviveai.search.SearchProblem;
import com.surviveai.search.SearchResult;
import com.surviveai.search.SearchStep;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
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
 * go to the older entry). BFS adds each cell once. h comes from the problem's heuristic. Iterative deepening starts
 * over for every depth limit and may expand a cell again by a shorter route, so its depth and limit are noted for each
 * expansion as it happens.
 */
public final class SearchNarrator {

    private final SearchResult<Position> recorded;
    private final SearchProblem<Position> problem;
    private final String name;
    private final Map<Position, Position> parent = new HashMap<>();
    private final Set<Position> known = new HashSet<>();
    private final List<Integer> depths = new ArrayList<>();   // IDS: depth of each expansion
    private final List<Integer> limits = new ArrayList<>();   // IDS: depth limit in force at each expansion

    public SearchNarrator(SearchResult<Position> recorded, SearchProblem<Position> problem, String algorithmName) {
        this.recorded = recorded;
        this.problem = problem;
        this.name = algorithmName;
        Set<Position> expanded = new HashSet<>();
        // Greedy queues a cell again for every neighbour, all with the same h, and the oldest of those entries wins.
        boolean firstAdditionWins = algorithmName.equals("Greedy");
        boolean deepening = algorithmName.equals("IDS");
        // IDS may hold several entries for one cell, at different depths. Its stack is replayed here entry by entry,
        // skipping the stale ones by the same rule the search uses, to know which route each expansion came from.
        Deque<Entry> stack = new ArrayDeque<>();
        Map<Position, Integer> expandedAt = new HashMap<>();
        int limit = 0;
        Position from = null;
        for (SearchStep<Position> step : recorded.steps()) {
            Position s = step.state();
            if (step.type() == SearchStep.Type.NEW_ITERATION) {
                limit++;
                expanded.clear();
                known.clear();
                parent.clear();
                stack.clear();
                expandedAt.clear();
                from = null;
            } else if (step.type() == SearchStep.Type.EXPAND) {
                if (deepening) {
                    Entry entry = stack.pop();
                    while (!entry.state.equals(s) || expandedAt.getOrDefault(s, Integer.MAX_VALUE) <= entry.depth) {
                        entry = stack.pop();
                    }
                    if (entry.from != null) {
                        parent.put(s, entry.from);
                    }
                    expandedAt.put(s, entry.depth);
                    depths.add(entry.depth);
                    limits.add(limit);
                }
                expanded.add(s);
                from = s;
            } else {
                known.add(s);
                if (deepening) {
                    stack.push(new Entry(s, from, from == null ? 0 : expandedAt.get(from) + 1));
                } else if (from != null && !s.equals(problem.start()) && !expanded.contains(s)) {
                    if (firstAdditionWins) {
                        parent.putIfAbsent(s, from);
                    } else {
                        parent.put(s, from);
                    }
                }
            }
        }
    }

    private record Entry(Position state, Position from, int depth) {}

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
        if (name.equals("IDS")) {
            return "IDS, depth limit " + limits.get(expansion - 1) + ": expands " + at(p) + " at depth "
                    + depths.get(expansion - 1) + ". " + waiting + " cells waiting.";
        }
        return switch (name) {
            case "BFS" -> "BFS takes the oldest cell in its queue: " + at(p) + ", " + g + " moves from the start. " + waiting + " cells waiting.";
            case "DFS" -> "DFS dives from the newest cell on its stack: " + at(p) + ", depth " + g + ". " + waiting + " cells waiting.";
            case "Greedy" -> "Greedy picks the cell that looks closest: " + at(p) + ", h = " + h + ". It ignores the " + g + " moves already paid.";
            default -> "A* expands " + at(p) + ": f = g " + g + " + h " + h + " = " + (g + h) + ", the lowest on its frontier. " + waiting + " cells waiting.";
        };
    }

    /** A calmer line for a replay too fast to read cell by cell. */
    public String summary(int expansion, int waiting) {
        if (!name.equals("IDS") || expansion <= 0 || expansion > recorded.explored().size()) {
            return narrate(expansion, waiting);
        }
        return "IDS is searching with depth limit " + limits.get(expansion - 1) + ". Every new limit starts again from the start.";
    }

    private String outcome() {
        if (!recorded.found()) {
            return "No path to the exit. I explored " + recorded.nodesExpanded() + " cells.";
        }
        if (name.equals("IDS")) {
            return "Path found: " + recorded.pathLength() + " moves at depth limit " + limits.get(limits.size() - 1)
                    + ", after " + recorded.nodesExpanded() + " expansions over all limits. It is a shortest path.";
        }
        boolean shortest = name.equals("BFS") || name.equals("A*");
        return "Path found: " + recorded.pathLength() + " moves after expanding " + recorded.nodesExpanded() + " cells."
                + (shortest ? " It is a shortest path." : " It is not guaranteed to be the shortest.");
    }

    private static String at(Position p) {
        return "(" + p.x() + "," + p.y() + ")";
    }
}
