package com.surviveai.metrics;

import com.surviveai.level.Level;
import com.surviveai.level.Levels;
import com.surviveai.model.GameMap;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithms;

/**
 * Command-line benchmark over all built-in levels (start -> exit, same problem for every algorithm).
 * Run after compiling: java -cp target/classes com.surviveai.metrics.BenchmarkCli
 */
public final class BenchmarkCli {
    private BenchmarkCli() {}

    public static void main(String[] args) {
        System.out.println("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name")
                + ", " + Runtime.getRuntime().availableProcessors() + " processors");
        BenchmarkRunner runner = new BenchmarkRunner();
        for (Level level : Levels.all()) {
            GameMap map = level.loadMap();
            System.out.printf("%n%s (%dx%d)%n", level.name(), map.width(), map.height());
            System.out.print(runner.run(GridSearchProblem.forMap(map), SearchAlgorithms.all()).toTable());
        }
    }
}
