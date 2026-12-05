package com.surviveai.search;

import static com.surviveai.search.SearchTestUtil.assertValidPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Cross-checks all four algorithms on many seeded random maps (fixed seed => reproducible).
 * Properties: all agree on whether a path exists; A* and BFS return the same (shortest) length;
 * DFS and Greedy return valid paths that are never shorter than the shortest.
 */
class AlgorithmComparisonPropertyTest {

    private static final int MAPS = 400;

    @Test
    void algorithmsAgreeOnRandomMaps() {
        Random rnd = new Random(20261201L);
        BreadthFirstSearch bfs = new BreadthFirstSearch();
        DepthFirstSearch dfs = new DepthFirstSearch();
        GreedyBestFirstSearch greedy = new GreedyBestFirstSearch();
        AStarSearch astar = new AStarSearch();
        IterativeDeepeningSearch ids = new IterativeDeepeningSearch();

        int solvable = 0;
        int dfsLonger = 0;
        int greedyLonger = 0;

        for (int i = 0; i < MAPS; i++) {
            int w = 6 + rnd.nextInt(10);
            int h = 6 + rnd.nextInt(10);
            TileType[][] tiles = new TileType[h][w];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    tiles[y][x] = rnd.nextDouble() < 0.28 ? TileType.WALL : TileType.FLOOR;
                }
            }
            Position start = new Position(0, 0);
            Position goal = new Position(w - 1, h - 1);
            tiles[0][0] = TileType.FLOOR;
            tiles[h - 1][w - 1] = TileType.FLOOR;
            GameMap map = new GameMap(tiles, start, goal);
            GridSearchProblem problem = GridSearchProblem.forMap(map);

            SearchResult<Position> b = bfs.search(problem);
            SearchResult<Position> d = dfs.search(problem);
            SearchResult<Position> g = greedy.search(problem);
            SearchResult<Position> a = astar.search(problem);

            assertEquals(b.found(), d.found(), "DFS existence mismatch, map #" + i);
            assertEquals(b.found(), g.found(), "Greedy existence mismatch, map #" + i);
            assertEquals(b.found(), a.found(), "A* existence mismatch, map #" + i);
            SearchResult<Position> it = ids.search(problem);
            assertEquals(b.found(), it.found(), "IDS existence mismatch, map #" + i);
            if (!b.found()) {
                continue;
            }
            solvable++;
            assertEquals(b.pathLength(), a.pathLength(), "A* must be optimal, map #" + i);
            assertEquals(b.pathLength(), it.pathLength(), "IDS must be optimal, map #" + i);
            assertValidPath(map, start, goal, it.path());
            assertValidPath(map, start, goal, d.path());
            assertValidPath(map, start, goal, g.path());
            assertValidPath(map, start, goal, a.path());
            assertTrue(d.pathLength() >= b.pathLength());
            assertTrue(g.pathLength() >= b.pathLength());
            if (d.pathLength() > b.pathLength()) {
                dfsLonger++;
            }
            if (g.pathLength() > b.pathLength()) {
                greedyLonger++;
            }
        }
        // Sanity of the experiment itself, and empirical evidence that DFS/Greedy are not optimal.
        assertTrue(solvable > MAPS / 4, "too few solvable maps: " + solvable);
        assertTrue(dfsLonger > 0, "expected DFS to be non-optimal on at least one map");
        System.out.printf("random maps: %d, solvable: %d, DFS longer than shortest: %d, Greedy longer: %d%n",
                MAPS, solvable, dfsLonger, greedyLonger);
    }
}
