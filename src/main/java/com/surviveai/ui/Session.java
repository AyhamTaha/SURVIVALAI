package com.surviveai.ui;

import com.surviveai.character.CharacterSpec;
import com.surviveai.character.CharacterSpecs;
import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.visual.Mood;
import java.util.List;

/** What the player has chosen so far; shared by the menu, the survivor screen and the game. */
public final class Session {

    public final List<CharacterSpec> characters = CharacterSpecs.available();
    public final List<PlayableLevel> levels = PlayableLevels.all();
    public int character;
    public int outfit;
    public int level;
    public Mood mood = Mood.GOLDEN;

    public Session() {
        character = characters.size() > 1 ? characters.size() - 1 : 0;
    }

    public CharacterSpec spec() {
        return characters.get(character);
    }
}
