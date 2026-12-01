package com.surviveai.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchResult;
import org.junit.jupiter.api.Test;

class IslandGeneratorTest {

    @Test
    void generatesTheDocumentedSizeAndIsSolvable() {
        IslandGenerator.Island island = IslandGenerator.generate(1);
        GameMap map = island.map();
        assertEquals(IslandGenerator.WIDTH, map.width());
        assertEquals(IslandGenerator.HEIGHT, map.height());
        SearchResult<Position> r = new BreadthFirstSearch().search(GridSearchProblem.forMap(map));
        assertTrue(r.found(), "exit must be reachable");
        assertTrue(r.pathLength() >= 15, "a real trip, not a hop: " + r.pathLength());
    }

    @Test
    void sameSeedGivesTheSameIslandAndDifferentSeedsDiffer() {
        IslandGenerator.Island a = IslandGenerator.generate(3), b = IslandGenerator.generate(3), c = IslandGenerator.generate(7);
        assertEquals(a.seed(), b.seed());
        boolean same = true, differs = false;
        for (int y = 0; y < a.map().height(); y++) {
            for (int x = 0; x < a.map().width(); x++) {
                Position p = new Position(x, y);
                same &= a.map().tileAt(p) == b.map().tileAt(p) && a.terrain().ground(x, y) == b.terrain().ground(x, y)
                        && a.terrain().object(x, y) == b.terrain().object(x, y);
                differs |= a.terrain().object(x, y) != c.terrain().object(x, y);
            }
        }
        assertTrue(same, "deterministic");
        assertTrue(differs, "different seeds should give different islands");
    }

    @Test
    void logicMapAndLookAgree() {
        IslandGenerator.Island island = IslandGenerator.generate(1);
        GameMap map = island.map();
        TerrainMap t = island.terrain();
        int food = 0, water = 0;
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                Position p = new Position(x, y);
                if (t.ground(x, y) == Ground.WATER) {
                    water++;
                    assertEquals(TileType.WALL, map.tileAt(p), "water is not walkable");
                }
                if (t.object(x, y) != Obj.NONE) {
                    assertEquals(TileType.WALL, map.tileAt(p), "objects are obstacles at " + p);
                }
                if (t.hasFood(x, y)) {
                    food++;
                    assertEquals(TileType.FOOD, map.tileAt(p));
                }
            }
        }
        assertTrue(food >= 4 && food <= 7, "food bushes: " + food);
        assertTrue(water > 40, "a lagoon and a pond exist: " + water);
    }

    @Test
    void biomesAreVariedAndTheExitHasADockOnTheWater() {
        IslandGenerator.Island island = IslandGenerator.generate(1);
        TerrainMap t = island.terrain();
        boolean[] seen = new boolean[Ground.values().length];
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                seen[t.ground(x, y).ordinal()] = true;
            }
        }
        for (Ground g : new Ground[] {Ground.MEADOW, Ground.FOREST, Ground.SAND, Ground.WATER, Ground.DIRT}) {
            assertTrue(seen[g.ordinal()], "island should contain " + g);
        }
        assertTrue(t.hasDock());
        Position exit = island.map().exit();
        assertEquals(Ground.WATER, t.ground(exit.x() + t.exitDx(), exit.y() + t.exitDy()), "dock points into the water");
        assertEquals(Obj.TENT, t.object(1, 8));
        assertEquals(Obj.FIRE, t.object(3, 8));
    }

    @Test
    void deriveWorksForTextMapsWithoutChangingTheLogic() {
        GameMap maze = com.surviveai.map.MapLoader.loadResource("/maps/level1.txt");
        TerrainMap a = TerrainMap.derive(maze, 5), b = TerrainMap.derive(maze, 5);
        assertEquals(maze.width(), a.width());
        boolean treesOnWalls = true, nothingOnFloor = true, same = true;
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                Position p = new Position(x, y);
                boolean wall = !maze.isWalkable(p);
                treesOnWalls &= !wall || a.object(x, y) != Obj.NONE;
                nothingOnFloor &= wall || a.object(x, y) == Obj.NONE;
                same &= a.object(x, y) == b.object(x, y) && a.ground(x, y) == b.ground(x, y);
                assertEquals(maze.tileAt(p) == TileType.FOOD, a.hasFood(x, y));
            }
        }
        assertTrue(treesOnWalls && nothingOnFloor && same);
        assertNotEquals(a.object(0, 0), Obj.NONE, "border is forest");
    }
}
