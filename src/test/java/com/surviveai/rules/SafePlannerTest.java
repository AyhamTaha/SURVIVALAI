package com.surviveai.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.map.MapLoader;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.AStarSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SafePlannerTest {

    private static final SearchAlgorithm ASTAR = new AStarSearch();

    @Test
    void dangerZoneIsTheEnemyCellAndItsWalkableNeighbours() {
        GameMap map = MapLoader.parse("S....\n.###.\n....E");
        assertEquals(Set.of(new Position(2, 0), new Position(1, 0), new Position(3, 0)),
                SafePlanner.dangerZone(map, new Position(2, 0)));
        assertEquals(Set.of(), SafePlanner.dangerZone(map, null));
    }

    @Test
    void avoidsTheDangerZoneWhenThereIsAWayAround() {
        GameMap map = MapLoader.parse("S....\n.###.\n....E");
        Position enemy = new Position(2, 0);
        assertTrue(ASTAR.search(GridSearchProblem.forMap(map)).path().contains(enemy), "the plain route goes through it");
        var plan = SafePlanner.plan(map, map.start(), map.exit(), enemy, ASTAR, false);
        assertTrue(plan.avoidedEnemy());
        assertTrue(plan.result().found());
        for (Position p : plan.result().path()) {
            assertFalse(SafePlanner.dangerZone(map, enemy).contains(p), "path enters the zone at " + p);
        }
    }

    @Test
    void corridorFallsBackAndSaysSo() {
        GameMap map = MapLoader.parse("S..........E");
        var plan = SafePlanner.plan(map, map.start(), map.exit(), new Position(6, 0), ASTAR, false);
        assertFalse(plan.avoidedEnemy());
        assertTrue(plan.result().found());
        assertEquals(11, plan.result().pathLength());
    }

    @Test
    void goalNextToEnemyStaysReachable() {
        GameMap map = MapLoader.parse("S...E\n.....");
        var plan = SafePlanner.plan(map, map.start(), map.exit(), new Position(4, 1), ASTAR, false);
        assertTrue(plan.avoidedEnemy());
        assertEquals(map.exit(), plan.result().path().get(plan.result().path().size() - 1));
    }

    @Test
    void canLeaveWhenStandingInTheZone() {
        GameMap map = MapLoader.parse("S...E\n.....");
        var plan = SafePlanner.plan(map, map.start(), map.exit(), new Position(0, 1), ASTAR, false);
        assertTrue(plan.avoidedEnemy());
        assertEquals(map.start(), plan.result().path().get(0));
    }

    @Test
    void noEnemyEqualsPlainSearch() {
        GameMap map = PlayableLevels.all().get(3).map();
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            var plain = algo.search(GridSearchProblem.forMap(map), true);
            var plan = SafePlanner.plan(map, map.start(), map.exit(), null, algo, true);
            assertTrue(plan.avoidedEnemy(), algo.name());
            assertEquals(plain.path(), plan.result().path(), algo.name());
            assertEquals(plain.steps(), plan.result().steps(), algo.name());
        }
    }

    @Test
    void aStarAgentWithReplanningEscapesLevel4() {
        PlayableLevel level = PlayableLevels.all().get(3);
        GameEngine engine = level.newEngine();
        EnemyController enemy = new EnemyController(engine, EnemySpawn.choose(level.map()).orElseThrow());
        List<Position> route = route(engine, enemy);
        for (int turn = 0; turn < 500 && engine.status() == GameStatus.PLAYING; turn++) {
            engine.tryMove(Direction.between(route.get(0), route.get(1)));
            route = route.subList(1, route.size());
            var event = enemy.afterPlayerMove();
            if (engine.status() == GameStatus.PLAYING
                    && (event == EnemyController.Event.MOVED || event == EnemyController.Event.HIT)) {
                route = route(engine, enemy);
            }
        }
        assertEquals(GameStatus.WON, engine.status(), "energy left " + engine.energy() + " after " + engine.moves());
    }

    private static List<Position> route(GameEngine engine, EnemyController enemy) {
        return SafePlanner.plan(engine.map(), engine.player(), engine.map().exit(), enemy.position(), ASTAR, false)
                .result().path();
    }
}
