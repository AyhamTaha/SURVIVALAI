package com.surviveai.metrics;

import com.surviveai.map.MapFormatException;
import com.surviveai.map.MapLoader;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.playback.SearchTrace;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Console program for the report and the live demonstration.
 * <pre>
 *   java -cp target/classes com.surviveai.metrics.TraceCli            all algorithms on the small example, with traces
 *   java -cp target/classes com.surviveai.metrics.TraceCli A*         one algorithm
 *   java -cp target/classes com.surviveai.metrics.TraceCli A* my.txt  one algorithm on your own map file
 *   java -cp target/classes com.surviveai.metrics.TraceCli tests      the special test cases
 * </pre>
 */
public final class TraceCli {
    private TraceCli() {}

    private static final String EXAMPLE = "/maps/example.txt";

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        if (args.length > 0 && args[0].equalsIgnoreCase("tests")) {
            tests(out);
            return;
        }
        GameMap map = args.length > 1 ? MapLoader.parse(Files.readString(Path.of(args[1]))) : MapLoader.loadResource(EXAMPLE);
        String wanted = args.length > 0 ? args[0] : "all";
        boolean any = false;
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            if (wanted.equalsIgnoreCase("all") || wanted.equalsIgnoreCase(algo.name())) {
                run(out, algo, map);
                any = true;
            }
        }
        if (!any) {
            out.println("Unknown algorithm '" + wanted + "'. Use BFS, DFS, Greedy, A*, IDS, all or tests.");
        }
    }

    static void run(PrintStream out, SearchAlgorithm algo, GameMap map) {
        GridSearchProblem problem = GridSearchProblem.forMap(map);
        SearchResult<Position> r = algo.search(problem, true);
        out.println();
        out.println("=== " + algo.name() + " ===");
        out.println("Initial state: " + SearchTrace.label(map.start()) + "   Goal state: " + SearchTrace.label(map.exit())
                + "   Map: " + map.width() + "x" + map.height());
        out.println("Action order: Up, Right, Down, Left. Every action costs 1. Goal test when a state is expanded.");
        if (algo.name().equals("A*") || algo.name().equals("Greedy")) {
            out.println("Heuristic: h(n) = |x - " + map.exit().x() + "| + |y - " + map.exit().y() + "|  (Manhattan distance)");
        }
        out.println();
        int limit = -1;
        for (SearchTrace.Row row : SearchTrace.of(r, problem, algo.name()).rows()) {
            if (row.limit() != limit) {
                limit = row.limit();
                out.println("-- depth limit " + limit + " --");
            }
            out.printf("%3d  expand %-6s | frontier: %s%n", row.step(), SearchTrace.label(row.expanded()), row.frontier());
            out.println("     " + row.decision());
        }
        out.println();
        if (!r.found()) {
            out.println("Outcome: FAILURE, no path exists. Nodes expanded: " + r.nodesExpanded());
            return;
        }
        List<String> states = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        for (int i = 0; i < r.path().size(); i++) {
            states.add(SearchTrace.label(r.path().get(i)));
            if (i > 0) {
                Direction d = Direction.between(r.path().get(i - 1), r.path().get(i));
                actions.add(d.name().charAt(0) + d.name().substring(1).toLowerCase());
            }
        }
        out.println("Outcome: SOLVED");
        out.println("Path:    " + String.join(" -> ", states));
        out.println("Actions: " + String.join(", ", actions));
        out.println("Number of actions: " + r.pathLength() + "   Path cost: " + r.pathLength());
        if (algo.name().equals("A*")) {
            out.println("On the path (g, h, f):");
            for (int g = 0; g < r.path().size(); g++) {
                Position p = r.path().get(g);
                int h = problem.heuristic(p);
                out.println("   " + SearchTrace.label(p) + "  g=" + g + "  h=" + h + "  f=" + (g + h));
            }
        }
        out.println("Nodes expanded: " + r.nodesExpanded() + (algo.name().equals("IDS") ? " (all depth limits together)" : ""));
        AlgorithmStats s = new BenchmarkRunner().run(problem, List.of(algo)).stats().get(0);
        out.println("Search time: " + ComparisonReport.formatNanos(s.medianNanos()) + " (median of "
                + BenchmarkRunner.DEFAULT_MEASURED_RUNS + " runs after " + BenchmarkRunner.DEFAULT_WARMUP_RUNS + " warm-up runs)");
        out.println("Check: every action is legal and the last state passes the goal test: " + verify(map, problem, r.path()));
    }

    /** True if the path starts at the start, moves one legal step at a time and ends in the goal. */
    static boolean verify(GameMap map, GridSearchProblem problem, List<Position> path) {
        if (path.isEmpty() || !path.get(0).equals(problem.start()) || !problem.isGoal(path.get(path.size() - 1))) {
            return false;
        }
        for (int i = 1; i < path.size(); i++) {
            if (!map.neighbors(path.get(i - 1)).contains(path.get(i))) {
                return false;
            }
        }
        return true;
    }

    private static void tests(PrintStream out) {
        GameMap example = MapLoader.loadResource(EXAMPLE);
        out.println("Test 1: the initial state already satisfies the goal (start = goal = (0,0))");
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            report(out, algo, new GridSearchProblem(example, example.start(), example.start()));
        }
        out.println();
        out.println("Test 2: invalid input (example_invalid.txt has two start cells)");
        try {
            MapLoader.loadResource("/maps/example_invalid.txt");
            out.println("   not rejected");
        } catch (MapFormatException e) {
            out.println("   rejected: " + e.getMessage());
        }
        out.println();
        out.println("Test 3: unreachable goal (example_unreachable.txt, a wall separates the exit)");
        GameMap split = MapLoader.loadResource("/maps/example_unreachable.txt");
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            report(out, algo, GridSearchProblem.forMap(split));
        }
        out.println();
        out.println("Test 4: cycles and repeated states (the small example contains a loop)");
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            report(out, algo, GridSearchProblem.forMap(example));
        }
    }

    private static void report(PrintStream out, SearchAlgorithm algo, GridSearchProblem problem) {
        SearchResult<Position> r = algo.search(problem, false);
        out.printf("   %-7s %-8s actions: %2s   expanded: %d%n", algo.name(), r.found() ? "solved" : "failure",
                r.found() ? String.valueOf(r.pathLength()) : "-", r.nodesExpanded());
    }
}
