package com.surviveai.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.character.CharacterSpecs;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Resource lookups and the silent paths only: no audio is started. */
class SoundFilesTest {

    @Test
    void everyCueFileExists() throws IOException {
        List<String> paths = new ArrayList<>(List.of(Sounds.WAVES, Sounds.RAIN));
        for (Sounds.Cue cue : Sounds.Cue.values()) {
            paths.add(cue.path());
        }
        assertEquals(9, paths.size());
        for (String path : paths) {
            try (InputStream in = Sounds.class.getResourceAsStream(path)) {
                assertNotNull(in, "missing " + path);
                assertEquals("RIFF", new String(in.readNBytes(4)), path + " is not a WAV file");
            }
        }
    }

    @Test
    void aMissingFileIsSilentNotAnError() {
        assertNull(Sounds.load("/pack/sounds/no-such-file.wav"));
    }

    @Test
    void muteSwitchesBackAndForth() {
        Sounds sounds = new Sounds();
        assertTrue(sounds.toggleMute());
        sounds.play(Sounds.Cue.STEP);
        sounds.ambient(true);
        sounds.stopAll();                    // forget the rain, so that unmuting starts nothing here
        assertFalse(sounds.toggleMute());
    }

    @Test
    void voicesCanBeSwitchedOffAndOnAgain() {
        Sounds sounds = new Sounds();
        assertTrue(sounds.voicesOn(), "voices are on when the game starts");
        assertFalse(sounds.toggleVoices());
        assertFalse(sounds.voicesOn());
        sounds.voice("ayham");               // switched off: starts nothing
        assertTrue(sounds.toggleVoices());
    }

    @Test
    void aCharacterWithoutAVoiceIsSilentNotAnError() {
        new Sounds().voice("explorer");
        assertEquals("/sprites/characters/ayham.wav", Sounds.voicePath("ayham"));
    }

    @Test
    void teamVoicesThatArePresentCanBeLoaded() throws IOException {
        for (String id : CharacterSpecs.TEAM_IDS) {
            try (InputStream in = Sounds.class.getResourceAsStream(Sounds.voicePath(id))) {
                if (in != null) {            // the recordings are private: a fresh clone has none
                    assertEquals("RIFF", new String(in.readNBytes(4)), id + " is not a WAV file");
                    assertNotNull(Sounds.load(Sounds.voicePath(id)), "JavaFX cannot play " + id);
                }
            }
        }
    }
}
