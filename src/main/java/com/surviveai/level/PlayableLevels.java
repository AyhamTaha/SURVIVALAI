package com.surviveai.level;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.rules.GameRules;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.visual.IslandGenerator;
import com.surviveai.visual.TerrainMap;
import java.util.ArrayList;
import java.util.List;

/**
 * All levels shown in the game: the three original text-map levels (given the island look automatically) plus a
 * generated island. Energy rules of the island are calibrated like the others: the shortest path survives with a margin.
 */
public final class PlayableLevels {
    private PlayableLevels() {}

    public static final int ISLAND_SEED = 1;

    public static List<PlayableLevel> all() {
        List<PlayableLevel> list = new ArrayList<>();
        int i = 1;
        for (Level level : Levels.all()) {
            GameMap map = level.loadMap();
            list.add(new PlayableLevel(level.name(), map, TerrainMap.derive(map, i++), level.rules()));
        }
        IslandGenerator.Island island = IslandGenerator.generate(ISLAND_SEED);
        int shortest = new BreadthFirstSearch().search(GridSearchProblem.forMap(island.map())).pathLength();
        list.add(new PlayableLevel("Level 4 - Island", island.map(), island.terrain(),
                new GameRules(shortest + 20, shortest + 6, 1, 10)));
        return list;
    }

    /** Convenience for tests and tools: the exit position of a level. */
    public static Position exitOf(PlayableLevel level) {
        return level.map().exit();
    }
}
