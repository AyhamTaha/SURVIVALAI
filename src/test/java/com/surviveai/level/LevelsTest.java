package com.surviveai.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameStatus;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.DepthFirstSearch;
import com.surviveai.search.GreedyBestFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchResult;
import java.util.List;
import org.junit.jupiter.api.Test;

class LevelsTest {

    @Test
    void threeLevelsWithDistinctNames() {
        List<Level> levels = Levels.all();
        assertEquals(3, levels.size());
        assertEquals(3, levels.stream().map(Level::name).distinct().count());
    }

    @Test
    void everyLevelLoadsAndTheShortestPathIsSurvivable() {
        for (Level level : Levels.all()) {
            GameMap map = level.loadMap();
            SearchResult<Position> bfs = new BreadthFirstSearch().search(GridSearchProblem.forMap(map));
            assertTrue(bfs.found(), level.name() + " must be solvable");
            GameEngine engine = level.newEngine();
            assertEquals(GameStatus.WON, engine.preview(bfs.path()).status(),
                    level.name() + ": shortest path must survive with its energy rules");
        }
    }

    /** Backlog #9: the open levels exist so the algorithms visibly differ. */
    @Test
    void openLevelsSeparateTheAlgorithms() {
        for (Level level : List.of(Levels.all().get(1), Levels.all().get(2))) {
            GridSearchProblem problem = GridSearchProblem.forMap(level.loadMap());
            int shortest = new BreadthFirstSearch().search(problem).pathLength();
            SearchResult<Position> dfs = new DepthFirstSearch().search(problem);
            int greedy = new GreedyBestFirstSearch().search(problem).pathLength();
            assertTrue(dfs.pathLength() >= shortest * 1.5, level.name() + ": DFS should be much longer");
            assertTrue(greedy >= shortest, level.name());
            // and the long DFS path does not survive the level's energy
            assertEquals(GameStatus.LOST, level.newEngine().preview(dfs.path()).status(),
                    level.name() + ": DFS path should run out of energy");
        }
    }
}
