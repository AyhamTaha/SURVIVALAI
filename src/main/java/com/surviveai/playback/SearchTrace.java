package com.surviveai.playback;

import com.surviveai.model.Position;
import com.surviveai.search.SearchProblem;
import com.surviveai.search.SearchResult;
import com.surviveai.search.SearchStep;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns a recorded search into a table with one row per expansion: the expanded cell, what the frontier holds
 * afterwards and what was decided about each successor. The search classes are not changed: the frontier is rebuilt
 * from the recorded events with the same ordering rule each algorithm uses, and every row checks that this rebuilt
 * frontier hands out exactly the cell the real search expanded.
 */
public final class SearchTrace {

    /**
     * @param limit    depth limit in force (IDS), otherwise -1
     * @param frontier the frontier after the expansion, next cell first
     */
    public record Row(int step, int limit, Position expanded, String frontier, String decision) {}

    /** One frontier entry; {@code seq} is the insertion number that breaks ties. */
    private record Entry(Position state, int g, int h, long seq) {}

    private final List<Row> rows;

    private SearchTrace(List<Row> rows) {
        this.rows = List.copyOf(rows);
    }

    public List<Row> rows() {
        return rows;
    }

    /** @param recorded a result of running {@code algorithmName} on {@code problem} with recording on */
    public static SearchTrace of(SearchResult<Position> recorded, SearchProblem<Position> problem, String algorithmName) {
        boolean aStar = algorithmName.equals("A*");
        boolean greedy = algorithmName.equals("Greedy");
        boolean deepening = algorithmName.equals("IDS");

        List<Entry> frontier = new ArrayList<>();          // kept in the order the entries will be taken
        Map<Position, Integer> done = new HashMap<>();     // expanded cells and the depth they were expanded at
        Map<Position, Integer> bestG = new HashMap<>();    // cheapest known cost (A*, BFS)
        List<Row> rows = new ArrayList<>();
        List<SearchStep<Position>> steps = recorded.steps();
        int limit = deepening ? 0 : -1;
        long seq = 0;
        Entry current = null;

        for (int i = 0; i < steps.size(); i++) {
            SearchStep<Position> step = steps.get(i);
            Position s = step.state();
            if (step.type() == SearchStep.Type.NEW_ITERATION) {
                limit++;
                frontier.clear();
                done.clear();
                bestG.clear();
                current = null;
                continue;
            }
            if (step.type() == SearchStep.Type.FRONTIER_ADD) {      // only the start of an iteration gets here
                insert(frontier, new Entry(s, 0, problem.heuristic(s), seq++), algorithmName);
                bestG.put(s, 0);
                continue;
            }
            // an expansion: take entries until a live one appears
            Entry taken = frontier.remove(0);
            while (isStale(taken, algorithmName, done, bestG)) {
                taken = frontier.remove(0);
            }
            if (!taken.state().equals(s)) {
                throw new IllegalStateException(algorithmName + " trace expected " + taken.state() + " but the search expanded " + s);
            }
            current = taken;
            done.put(s, taken.g());

            // the frontier after this expansion includes the additions that follow it
            List<Position> added = new ArrayList<>();
            while (i + 1 < steps.size() && steps.get(i + 1).type() == SearchStep.Type.FRONTIER_ADD) {
                Position n = steps.get(++i).state();
                Entry e = new Entry(n, current.g() + 1, problem.heuristic(n), seq++);
                bestG.merge(n, e.g(), Math::min);
                insert(frontier, e, algorithmName);
                added.add(n);
            }

            String decision;
            if (problem.isGoal(s)) {
                decision = "Goal reached: stop";
            } else if (deepening && taken.g() == limit) {
                decision = "At depth " + taken.g() + " = limit: cut off";
            } else {
                decision = decide(problem.neighbors(s), added, algorithmName);
            }

            StringBuilder shown = new StringBuilder();
            for (Entry e : frontier) {
                if (aStar && isStale(e, algorithmName, done, bestG)) {
                    continue;
                }
                if (shown.length() > 0) {
                    shown.append(aStar ? "; " : " ");
                }
                shown.append(label(e.state()));
                if (aStar) {
                    shown.append(" g=").append(e.g()).append(" h=").append(e.h()).append(" f=").append(e.g() + e.h());
                } else if (greedy) {
                    shown.append(" h=").append(e.h());
                } else if (deepening) {
                    shown.append("@").append(e.g());
                }
            }
            rows.add(new Row(rows.size() + 1, limit, s, shown.length() == 0 ? "empty" : shown.toString(), decision));
        }
        return new SearchTrace(rows);
    }

    /** Puts a new entry where the algorithm would take it from. */
    private static void insert(List<Entry> frontier, Entry e, String algorithm) {
        switch (algorithm) {
            case "DFS", "IDS" -> frontier.add(0, e);            // stack: newest first
            case "BFS" -> frontier.add(e);                     // queue: oldest first
            default -> {
                frontier.add(e);
                Comparator<Entry> priority = algorithm.equals("A*")
                        ? Comparator.comparingInt(x -> x.g() + x.h())
                        : Comparator.comparingInt(Entry::h);
                frontier.sort(priority.thenComparingLong(Entry::seq));
            }
        }
    }

    private static boolean isStale(Entry e, String algorithm, Map<Position, Integer> done, Map<Position, Integer> bestG) {
        return switch (algorithm) {
            case "DFS", "Greedy" -> done.containsKey(e.state());
            case "IDS" -> done.getOrDefault(e.state(), Integer.MAX_VALUE) <= e.g();
            case "A*" -> done.containsKey(e.state()) || e.g() > bestG.get(e.state());
            default -> false;                              // BFS never queues a cell twice
        };
    }

    private static String decide(List<Position> successors, List<Position> added, String algorithm) {
        List<String> add = new ArrayList<>();
        List<String> skip = new ArrayList<>();
        for (Position n : successors) {
            (added.contains(n) ? add : skip).add(label(n));
        }
        String why = switch (algorithm) {
            case "BFS" -> "already discovered";
            case "A*" -> "no cheaper route";
            case "IDS" -> "already expanded no deeper";
            default -> "already expanded";
        };
        String text = add.isEmpty() ? "Nothing to add" : "Add " + String.join(" ", add);
        return skip.isEmpty() ? text : text + "; skip " + String.join(" ", skip) + " (" + why + ")";
    }

    /** How a state is written in every table: (x,y). */
    public static String label(Position p) {
        return "(" + p.x() + "," + p.y() + ")";
    }
}
