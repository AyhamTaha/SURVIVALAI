package com.surviveai.level;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.rules.GameEngine;
import com.surviveai.rules.GameRules;

/** A playable level: a map resource plus the energy rules tuned for it. Pure data, no JavaFX. */
public record Level(String name, String resource, GameRules rules) {

    public GameMap loadMap() {
        return MapLoader.loadResource(resource);
    }

    public GameEngine newEngine() {
        return new GameEngine(loadMap(), rules);
    }
}
