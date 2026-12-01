package com.surviveai.level;

import com.surviveai.rules.GameRules;
import java.util.List;

/**
 * Built-in levels. Energy rules are calibrated so that the SHORTEST path is survivable on every level
 * (checked by LevelsTest), while the long paths of DFS and sometimes Greedy are not.
 *
 * Level 1: corridor maze, shortest 40 moves, start 30 + one food on the path = exactly enough.
 * Level 2: open field with scattered obstacles (seeded random, seed 26, 22x12, 22% walls, 5 food), shortest 28.
 * Level 3: larger open field (seeded random, seed 16, 30x16, 18% walls, 7 food), shortest 40.
 */
public final class Levels {
    private Levels() {}

    public static List<Level> all() {
        return List.of(
                new Level("Level 1 - Maze", "/maps/level1.txt", GameRules.defaults()),
                new Level("Level 2 - Open field", "/maps/level2.txt", new GameRules(45, 32, 1, 8)),
                new Level("Level 3 - Wide field", "/maps/level3.txt", new GameRules(60, 46, 1, 10)));
    }
}
