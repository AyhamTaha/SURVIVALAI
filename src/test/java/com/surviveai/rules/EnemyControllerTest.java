package com.surviveai.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.map.MapLoader;
import com.surviveai.model.Direction;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.rules.EnemyController.Event;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnemyControllerTest {

    private static final GameMap CORRIDOR = MapLoader.parse("S..........E");

    private static Event step(GameEngine engine, EnemyController enemy, Direction d) {
        engine.tryMove(d);
        return enemy.afterPlayerMove();
    }

    @Test
    void movesEverySecondPlayerMove() {
        GameEngine engine = new GameEngine(CORRIDOR);
        EnemyController enemy = new EnemyController(engine, new Position(9, 0));
        assertEquals(Event.WAITED, step(engine, enemy, Direction.RIGHT));
        assertEquals(new Position(9, 0), enemy.position());
        assertEquals(Event.MOVED, step(engine, enemy, Direction.RIGHT));
        assertEquals(new Position(8, 0), enemy.position());
    }

    @Test
    void walkingIntoTheEnemyHits() {
        GameEngine engine = new GameEngine(CORRIDOR);
        EnemyController enemy = new EnemyController(engine, new Position(1, 0));
        int before = engine.energy();
        assertEquals(Event.HIT, step(engine, enemy, Direction.RIGHT));
        assertEquals(before - 1 - EnemyController.DAMAGE, engine.energy());
        assertEquals(EnemyController.STUN_TURNS, enemy.stunTurns());
        for (int i = 0; i < EnemyController.STUN_TURNS; i++) {
            assertEquals(Event.STUNNED, step(engine, enemy, Direction.RIGHT));
            assertEquals(new Position(1, 0), enemy.position());
        }
        assertEquals(0, enemy.stunTurns());
        assertEquals(Event.WAITED, step(engine, enemy, Direction.RIGHT));
        assertEquals(Event.MOVED, step(engine, enemy, Direction.RIGHT));
        assertEquals(new Position(2, 0), enemy.position());
    }

    @Test
    void contactCosts15AndStuns3Turns() {
        GameEngine engine = new GameEngine(CORRIDOR);
        EnemyController enemy = new EnemyController(engine, new Position(3, 0));
        step(engine, enemy, Direction.RIGHT);                    // player 1, enemy 3
        int before = engine.energy();
        assertEquals(Event.HIT, step(engine, enemy, Direction.RIGHT));     // player 2, enemy steps 3 -> 2
        assertEquals(before - 1 - 15, engine.energy());
        assertEquals(3, enemy.stunTurns());
    }

    @Test
    void hitAtLowEnergyLoses() {
        GameEngine engine = new GameEngine(CORRIDOR, new GameRules(40, 10, 1, 0));
        EnemyController enemy = new EnemyController(engine, new Position(1, 0));
        assertEquals(Event.HIT, step(engine, enemy, Direction.RIGHT));
        assertEquals(GameStatus.LOST, engine.status());
        assertEquals(Event.NONE, enemy.afterPlayerMove());
    }

    @Test
    void reachingTheExitStopsTheEnemy() {
        GameEngine engine = new GameEngine(MapLoader.parse("SE..."));
        EnemyController enemy = new EnemyController(engine, new Position(4, 0));
        assertEquals(Event.NONE, step(engine, enemy, Direction.RIGHT));
        assertEquals(GameStatus.WON, engine.status());
        assertEquals(new Position(4, 0), enemy.position());
    }

    @Test
    void resetRestoresSpawn() {
        GameEngine engine = new GameEngine(CORRIDOR);
        EnemyController enemy = new EnemyController(engine, new Position(9, 0));
        step(engine, enemy, Direction.RIGHT);
        step(engine, enemy, Direction.RIGHT);
        step(engine, enemy, Direction.RIGHT);
        engine.reset();
        enemy.reset();
        assertEquals(new Position(9, 0), enemy.position());
        assertEquals(0, enemy.stunTurns());
        assertEquals(Event.WAITED, step(engine, enemy, Direction.RIGHT), "the move rhythm starts over");
    }

    @Test
    void sameInputsSameOutcome() {
        assertEquals(run(), run());
    }

    private static List<Object> run() {
        PlayableLevel level = PlayableLevels.all().get(1);
        GameEngine engine = level.newEngine();
        EnemyController enemy = new EnemyController(engine, EnemySpawn.choose(level.map()).orElseThrow());
        List<Object> trace = new ArrayList<>();
        Direction[] moves = {Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.DOWN, Direction.DOWN};
        for (int i = 0; i < 30; i++) {
            trace.add(step(engine, enemy, moves[i % moves.length]));
            trace.add(enemy.position());
            trace.add(engine.energy());
        }
        return trace;
    }

    @Test
    void spawnRespectsDistancesOnAllLevels() {
        for (PlayableLevel level : PlayableLevels.all()) {
            GameMap map = level.map();
            Position p = EnemySpawn.choose(map).orElseThrow(() -> new AssertionError("no spawn on " + level.name()));
            assertTrue(map.isWalkable(p), level.name());
            assertTrue(p.manhattanTo(map.start()) >= 8, level.name() + " too close to the start");
            assertTrue(p.manhattanTo(map.exit()) >= 3, level.name() + " too close to the exit");
        }
    }

    @Test
    void tinyMapHasNoSpawn() {
        assertTrue(EnemySpawn.choose(MapLoader.parse("S.E")).isEmpty());
        assertTrue(EnemySpawn.choose(MapLoader.parse("S#E")).isEmpty(), "no route to the exit");
    }

    @Test
    void damageOnlyWhilePlayingAndNeverNegative() {
        GameEngine engine = new GameEngine(MapLoader.parse("SE"));
        assertThrows(IllegalArgumentException.class, () -> engine.damage(-1));
        engine.tryMove(Direction.RIGHT);
        int energy = engine.energy();
        engine.damage(100);
        assertEquals(energy, engine.energy());
        assertEquals(GameStatus.WON, engine.status());
    }
}
