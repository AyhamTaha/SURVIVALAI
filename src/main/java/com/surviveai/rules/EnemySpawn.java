package com.surviveai.rules;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import java.util.Optional;

/**
 * Picks where the monster waits: near the middle of the shortest route, but not on top of the start or the exit.
 * Only cells that can be reached from the start count. Deterministic.
 */
public final class EnemySpawn {
    private EnemySpawn() {}

    private static final int FROM_START = 8;
    private static final int FROM_EXIT = 3;

    public static Optional<Position> choose(GameMap map) {
        var bfs = new BreadthFirstSearch();
        var route = bfs.search(GridSearchProblem.forMap(map));
        if (!route.found()) {
            return Optional.empty();
        }
        Position middle = route.path().get(route.path().size() / 2);
        Position best = null;
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                Position p = new Position(x, y);
                if (map.isWalkable(p) && p.manhattanTo(map.start()) >= FROM_START && p.manhattanTo(map.exit()) >= FROM_EXIT
                        && (best == null || p.manhattanTo(middle) < best.manhattanTo(middle))
                        && bfs.search(new GridSearchProblem(map, map.start(), p)).found()) {
                    best = p;
                }
            }
        }
        return Optional.ofNullable(best);
    }
}
