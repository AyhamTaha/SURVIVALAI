package com.surviveai.search;

import static com.surviveai.search.SearchTestUtil.assertValidPath;
import static com.surviveai.search.SearchTestUtil.map;
import static com.surviveai.search.SearchTestUtil.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class IterativeDeepeningSearchTest {

    private final IterativeDeepeningSearch ids = new IterativeDeepeningSearch();

    @Test
    void repeatsADeeperSearchForEveryLimit() {
        // limit 0: S.  limit 1: S, middle.  limit 2: S, middle, exit.
        SearchResult<Position> r = ids.search(GridSearchProblem.forMap(map("S.E")), true);
        assertEquals(List.of(p(0, 0), p(0, 0), p(1, 0), p(0, 0), p(1, 0), p(2, 0)), r.explored());
        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0)), r.path());
        assertEquals(6, r.nodesExpanded(), "expansions are counted across all limits");
        assertEquals(2, r.steps().stream().filter(s -> s.type() == SearchStep.Type.NEW_ITERATION).count(),
                "a marker before limit 1 and before limit 2");
    }

    @Test
    void givesUpOnlyWhenNothingLiesBeyondTheLimit() {
        SearchResult<Position> r = ids.search(GridSearchProblem.forMap(map("S..#E")), false);
        assertFalse(r.found());
        assertEquals(1 + 2 + 3, r.nodesExpanded(), "limits 0, 1 and 2; nothing is cut off at limit 2");
    }

    @Test
    void anEarlierDeeperVisitDoesNotBlockAShorterRoute() {
        // Neighbour order is Up, Right, Down, Left: depth first goes the long way round before trying Down.
        GameMap m = map("""
                S...
                .##.
                ...E
                """);
        SearchResult<Position> r = ids.search(GridSearchProblem.forMap(m), false);
        assertEquals(5, r.pathLength());
        assertValidPath(m, m.start(), m.exit(), r.path());
    }

    @Test
    void guaranteesShortestPathUnderUnitCost() {
        assertTrue(ids.guaranteesShortestPath());
        assertEquals("IDS", ids.name());
    }
}
