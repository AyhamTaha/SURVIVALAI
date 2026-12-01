package com.surviveai.level;

import com.surviveai.model.GameMap;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameRules;
import com.surviveai.visual.TerrainMap;

/** A level as the player sees it: the logic map, how it looks, and its energy rules. */
public record PlayableLevel(String name, GameMap map, TerrainMap terrain, GameRules rules) {

    public GameEngine newEngine() {
        return new GameEngine(map, rules);
    }
}
