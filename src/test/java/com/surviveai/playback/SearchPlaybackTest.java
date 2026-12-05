package com.surviveai.playback;

import static com.surviveai.search.SearchTestUtilAccess.map;
import static com.surviveai.search.SearchTestUtilAccess.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.model.GameMap;
import com.surviveai.search.IterativeDeepeningSearch;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.model.Position;
import com.surviveai.search.AStarSearch;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.DepthFirstSearch;
import com.surviveai.search.GreedyBestFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SearchPlaybackTest {

    private static final GameMap OPEN3 = map("""
            S..
            ...
            ..E
            """);

    static Stream<SearchAlgorithm> algorithms() {
        return Stream.of(new BreadthFirstSearch(), new DepthFirstSearch(),
                new GreedyBestFirstSearch(), new AStarSearch());
    }

    private static SearchResult<Position> bfs(GameMap m) {
        return new BreadthFirstSearch().search(GridSearchProblem.forMap(m), true);
    }

    @Test
    void everyNewDepthLimitClearsThePicture() {
        SearchPlayback<Position> pb = new SearchPlayback<>(
                new IterativeDeepeningSearch().search(GridSearchProblem.forMap(map("S.E")), true));
        assertEquals(6, pb.total(), "every expansion of every limit is one step");
        pb.seek(3);                                        // limit 1: start and middle expanded
        assertEquals(Set.of(p(0, 0), p(1, 0)), pb.snapshot().explored());
        pb.step();                                         // limit 2 starts again from the start
        assertEquals(Set.of(p(0, 0)), pb.snapshot().explored());
        assertEquals(Set.of(p(1, 0)), pb.snapshot().frontier());
        pb.stepBack();
        assertEquals(Set.of(p(0, 0), p(1, 0)), pb.snapshot().explored());
        pb.seek(6);
        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0)), pb.snapshot().path());
    }

    @Test
    void onlyAVeryLongReplayIsPlayedFaster() {
        for (PlayableLevel level : PlayableLevels.all()) {
            GridSearchProblem problem = GridSearchProblem.forMap(level.map());
            for (SearchAlgorithm algo : SearchAlgorithms.all()) {
                SearchPlayback<Position> pb = new SearchPlayback<>(algo.search(problem, true));
                if (algo.name().equals("IDS")) {
                    assertTrue(pb.total() / pb.pace() <= SearchPlayback.LONG_REPLAY + 1e-9, level.name());
                    assertTrue(pb.pace() > 1, level.name());
                } else {
                    assertEquals(1.0, pb.pace(), algo.name() + " on " + level.name() + " plays as before");
                }
            }
        }
    }

    @Test
    void startsWithOnlyStartOnFrontier() {
        SearchPlayback<Position> pb = new SearchPlayback<>(bfs(OPEN3));
        PlaybackSnapshot<Position> s = pb.snapshot();
        assertEquals(0, pb.position());
        assertEquals(9, pb.total());
        assertTrue(s.explored().isEmpty());
        assertEquals(Set.of(p(0, 0)), s.frontier());
        assertNull(s.current());
        assertTrue(s.path().isEmpty());
        assertFalse(pb.isFinished());
    }

    @Test
    void firstStepsMatchBfsHandTrace() {
        SearchPlayback<Position> pb = new SearchPlayback<>(bfs(OPEN3));
        pb.step();
        PlaybackSnapshot<Position> s = pb.snapshot();
        assertEquals(Set.of(p(0, 0)), s.explored());
        assertEquals(p(0, 0), s.current());
        assertEquals(Set.of(p(1, 0), p(0, 1)), s.frontier());
        pb.step();
        s = pb.snapshot();
        assertEquals(p(1, 0), s.current());
        assertEquals(Set.of(p(0, 1), p(2, 0), p(1, 1)), s.frontier());
        assertEquals(2, s.expanded());
    }

    @Test
    void finishingRevealsPathAndFurtherStepsDoNothing() {
        SearchResult<Position> r = bfs(OPEN3);
        SearchPlayback<Position> pb = new SearchPlayback<>(r);
        for (int i = 0; i < 20; i++) {
            pb.step();
        }
        assertTrue(pb.isFinished());
        assertEquals(9, pb.position());
        assertEquals(r.path(), pb.snapshot().path());
        assertEquals(p(2, 2), pb.snapshot().current());
    }

    @Test
    void stepBackUndoesStepExactly() {
        SearchPlayback<Position> pb = new SearchPlayback<>(bfs(OPEN3));
        pb.step();
        pb.step();
        pb.step();
        Set<Position> exploredAt3 = Set.copyOf(pb.snapshot().explored());
        Set<Position> frontierAt3 = Set.copyOf(pb.snapshot().frontier());
        Position currentAt3 = pb.snapshot().current();
        pb.step();
        pb.step();
        pb.stepBack();
        pb.stepBack();
        assertEquals(3, pb.position());
        assertEquals(exploredAt3, pb.snapshot().explored());
        assertEquals(frontierAt3, pb.snapshot().frontier());
        assertEquals(currentAt3, pb.snapshot().current());
    }

    @Test
    void stepBackAtZeroAndResetAndSeek() {
        SearchPlayback<Position> pb = new SearchPlayback<>(bfs(OPEN3));
        pb.stepBack();
        assertEquals(0, pb.position());
        pb.seek(5);
        assertEquals(5, pb.position());
        pb.seek(999);
        assertTrue(pb.isFinished());
        pb.seek(-4);
        assertEquals(0, pb.position());
        pb.seek(4);
        pb.reset();
        assertEquals(0, pb.position());
        assertTrue(pb.snapshot().explored().isEmpty());
    }

    @Test
    void seekEqualsSteppingForward() {
        SearchPlayback<Position> a = new SearchPlayback<>(bfs(OPEN3));
        SearchPlayback<Position> b = new SearchPlayback<>(bfs(OPEN3));
        for (int i = 0; i < 6; i++) {
            a.step();
        }
        b.seek(6);
        assertEquals(a.snapshot().explored(), b.snapshot().explored());
        assertEquals(a.snapshot().frontier(), b.snapshot().frontier());
        assertEquals(a.snapshot().current(), b.snapshot().current());
    }

    @Test
    void notFoundReplayEndsWithoutPath() {
        GameMap split = map("""
                S.#..
                ..#..
                ..#.E
                """);
        SearchPlayback<Position> pb = new SearchPlayback<>(bfs(split));
        pb.seek(pb.total());
        assertTrue(pb.isFinished());
        assertEquals(6, pb.snapshot().expanded());
        assertTrue(pb.snapshot().path().isEmpty());
    }

    @Test
    void blockedStartHasZeroStepsAndIsFinished() {
        GameMap split = map("""
                S.#..
                ..#..
                ..#.E
                """);
        SearchResult<Position> r = new BreadthFirstSearch().search(
                new GridSearchProblem(split, p(2, 0), p(4, 2)), true);
        SearchPlayback<Position> pb = new SearchPlayback<>(r);
        assertEquals(0, pb.total());
        assertTrue(pb.isFinished());
    }

    @Test
    void requiresRecordedSteps() {
        SearchResult<Position> quiet = new BreadthFirstSearch().search(GridSearchProblem.forMap(OPEN3), false);
        assertThrows(IllegalArgumentException.class, () -> new SearchPlayback<>(quiet));
        assertThrows(IllegalArgumentException.class, () -> new SearchPlayback<Position>(null));
    }

    /** For every algorithm and every position: current == the position-th expanded node; end state matches result. */
    @ParameterizedTest
    @MethodSource("algorithms")
    void replayAgreesWithResultForEveryAlgorithm(SearchAlgorithm algo) {
        SearchResult<Position> r = algo.search(GridSearchProblem.forMap(OPEN3), true);
        SearchPlayback<Position> pb = new SearchPlayback<>(r);
        assertEquals(r.nodesExpanded(), pb.total());
        List<Position> seen = new ArrayList<>();
        while (!pb.isFinished()) {
            pb.step();
            seen.add(pb.snapshot().current());
            assertEquals(r.explored().get(pb.position() - 1), pb.snapshot().current());
        }
        assertEquals(r.explored(), seen);
        assertEquals(Set.copyOf(r.explored()), pb.snapshot().explored());
        assertEquals(r.path(), pb.snapshot().path());
    }
}
