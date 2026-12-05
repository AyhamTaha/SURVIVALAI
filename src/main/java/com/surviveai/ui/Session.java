package com.surviveai.ui;

import com.surviveai.character.CharacterSpec;
import com.surviveai.character.CharacterSpecs;
import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.playback.WalkSpeed;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.visual.Mood;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What the player has chosen so far; shared by the menu, the survivor screen and the game. */
public final class Session {

    /** PLAY: you steer your hero. AGENT: a robot steers itself with the algorithm you pick. */
    public enum Mode { PLAY, AGENT }

    public final List<CharacterSpec> characters = CharacterSpecs.available();
    public final List<PlayableLevel> levels = PlayableLevels.all();
    public int character;
    public int outfit;
    public int level;
    public Mode mode = Mode.PLAY;
    public Mood mood = Mood.GOLDEN;
    public WalkSpeed walkSpeed = WalkSpeed.NORMAL;
    final Sounds sounds = new Sounds();

    /** The player's monster on/off choice per level; levels without a choice use the default. */
    private final Map<Integer, Boolean> enemyChoice = new HashMap<>();

    public Session() {
        character = characters.size() > 1 ? characters.size() - 1 : 0;
    }

    /** Level 1 is a narrow maze with nowhere to dodge, so it never has the monster. */
    public boolean enemyAvailable() {
        return level > 0;
    }

    /** On by default on Level 4 only. */
    public boolean enemyOn() {
        return enemyAvailable() && enemyChoice.getOrDefault(level, level == 3);
    }

    public void toggleEnemy() {
        if (enemyAvailable()) {
            enemyChoice.put(level, !enemyOn());
        }
    }

    /** Length of the shortest route from the start to the exit of the chosen level, found by BFS. */
    public int shortestMoves() {
        var map = levels.get(level).map();
        var result = new BreadthFirstSearch().search(new GridSearchProblem(map, map.start(), map.exit()));
        return result.found() ? result.path().size() - 1 : 0;
    }

    public CharacterSpec spec() {
        return characters.get(character);
    }
}
