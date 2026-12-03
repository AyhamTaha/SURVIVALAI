package com.surviveai.rules;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchProblem;
import com.surviveai.search.SearchResult;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Plans a route while the monster is around, using the same four search algorithms unchanged: only the problem they
 * are given differs. First the monster's cell and its neighbours are removed from the moves; if no route is left,
 * the plain problem is searched and the plan says so. This is repeated search on a changing map: it does not predict
 * where the monster goes and is not optimal against it.
 */
public final class SafePlanner {
    private SafePlanner() {}

    /** @param avoidedEnemy false when the only route goes through the danger zone */
    public record Plan(SearchResult<Position> result, SearchProblem<Position> problem, boolean avoidedEnemy) {}

    /** The monster's cell and the walkable cells next to it; empty when there is no monster. */
    public static Set<Position> dangerZone(GameMap map, Position enemy) {
        if (enemy == null) {
            return Set.of();
        }
        Set<Position> zone = new HashSet<>(map.neighbors(enemy));
        zone.add(enemy);
        return Set.copyOf(zone);
    }

    public static Plan plan(GameMap map, Position from, Position goal, Position enemy, SearchAlgorithm algo,
                            boolean record) {
        GridSearchProblem plain = new GridSearchProblem(map, from, goal);
        if (enemy != null) {
            SearchProblem<Position> careful = without(plain, dangerZone(map, enemy));
            SearchResult<Position> result = algo.search(careful, record);
            if (result.found()) {
                return new Plan(result, careful, true);
            }
        }
        return new Plan(algo.search(plain, record), plain, enemy == null);
    }

    /** The same problem with some cells no longer offered as moves; the start and the goal always stay. */
    private static SearchProblem<Position> without(GridSearchProblem base, Set<Position> blocked) {
        return new SearchProblem<>() {
            @Override
            public Position start() {
                return base.start();
            }

            @Override
            public boolean isGoal(Position state) {
                return base.isGoal(state);
            }

            @Override
            public List<Position> neighbors(Position state) {
                return base.neighbors(state).stream()
                        .filter(p -> !blocked.contains(p) || p.equals(base.start()) || p.equals(base.goal()))
                        .toList();
            }

            @Override
            public boolean isTraversable(Position state) {
                return base.isTraversable(state);
            }

            @Override
            public int heuristic(Position state) {
                return base.heuristic(state);
            }
        };
    }
}
