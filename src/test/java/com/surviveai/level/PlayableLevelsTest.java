package com.surviveai.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.Position;
import com.surviveai.rules.GameStatus;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchResult;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlayableLevelsTest {

    @Test
    void fourLevelsEachWithALookThatMatchesItsMap() {
        List<PlayableLevel> levels = PlayableLevels.all();
        assertEquals(4, levels.size());
        for (PlayableLevel l : levels) {
            assertEquals(l.map().width(), l.terrain().width(), l.name());
            assertEquals(l.map().height(), l.terrain().height(), l.name());
        }
        assertTrue(levels.get(3).terrain().hasDock(), "the island has a dock and a boat");
    }

    @Test
    void everyLevelIsSolvableAndItsShortestPathSurvives() {
        for (PlayableLevel l : PlayableLevels.all()) {
            SearchResult<Position> r = new BreadthFirstSearch().search(GridSearchProblem.forMap(l.map()));
            assertTrue(r.found(), l.name());
            assertEquals(GameStatus.WON, l.newEngine().preview(r.path()).status(), l.name() + ": calibrated energy");
        }
    }
}
