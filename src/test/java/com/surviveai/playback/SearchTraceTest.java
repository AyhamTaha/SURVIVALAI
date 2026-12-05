package com.surviveai.playback;

import static com.surviveai.search.SearchTestUtilAccess.map;
import static com.surviveai.search.SearchTestUtilAccess.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchTraceTest {

    private static final GameMap EXAMPLE = MapLoader.loadResource("/maps/example.txt");

    private static SearchTrace trace(String name, GameMap map) {
        SearchAlgorithm algo = SearchAlgorithms.all().stream().filter(a -> a.name().equals(name)).findFirst().orElseThrow();
        GridSearchProblem problem = GridSearchProblem.forMap(map);
        return SearchTrace.of(algo.search(problem, true), problem, name);
    }

    /** The rebuilt frontier must hand out exactly the cells the real search expanded, in order. */
    @Test
    void theRebuiltFrontierAgreesWithEveryRealSearch() {
        for (PlayableLevel level : PlayableLevels.all()) {
            for (SearchAlgorithm algo : SearchAlgorithms.all()) {
                GridSearchProblem problem = GridSearchProblem.forMap(level.map());
                SearchResult<Position> r = algo.search(problem, true);
                List<SearchTrace.Row> rows = SearchTrace.of(r, problem, algo.name()).rows();
                assertEquals(r.nodesExpanded(), rows.size(), algo.name() + " on " + level.name());
                for (int i = 0; i < rows.size(); i++) {
                    assertEquals(r.explored().get(i), rows.get(i).expanded());
                }
            }
        }
    }

    @Test
    void breadthFirstShowsItsQueue() {
        List<SearchTrace.Row> rows = trace("BFS", EXAMPLE).rows();
        assertEquals("(1,0) (0,1)", rows.get(0).frontier());
        assertEquals("(0,1) (2,0)", rows.get(1).frontier());
        assertTrue(rows.get(rows.size() - 1).decision().startsWith("Goal"));
    }

    @Test
    void aStarShowsGHAndF() {
        List<SearchTrace.Row> rows = trace("A*", EXAMPLE).rows();
        assertEquals("(1,0) g=1 h=3 f=4; (0,1) g=1 h=3 f=4", rows.get(0).frontier());
        assertEquals(7, rows.size());
    }

    @Test
    void iterativeDeepeningNamesTheLimitOfEveryRow() {
        List<SearchTrace.Row> rows = trace("IDS", map("S.E")).rows();
        assertEquals(List.of(0, 1, 1, 2, 2, 2), rows.stream().map(SearchTrace.Row::limit).toList());
        assertTrue(rows.get(0).decision().contains("cut off"));
        assertEquals(p(2, 0), rows.get(5).expanded());
    }

    @Test
    void theExampleSeparatesTheAlgorithms() {
        assertEquals(4, length("BFS"));
        assertEquals(10, length("DFS"));
        assertEquals(4, length("IDS"));
        assertEquals(4, length("A*"));
    }

    private static int length(String name) {
        GridSearchProblem problem = GridSearchProblem.forMap(EXAMPLE);
        return SearchAlgorithms.all().stream().filter(a -> a.name().equals(name)).findFirst().orElseThrow()
                .search(problem, false).pathLength();
    }
}
