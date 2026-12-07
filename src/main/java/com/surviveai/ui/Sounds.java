package com.surviveai.ui;

import com.surviveai.character.CharacterSpecs;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.media.AudioClip;

/**
 * Effects and ambience from the CC0 pack, plus the team's own hit voices. Sound is decoration: a missing file, an unreadable file or a machine
 * without an audio device only means silence, never an error.
 */
final class Sounds {

    enum Cue {
        STEP("Grass.wav", .22),
        FOOD("Bonus.wav", .6),
        SEARCH("Menu5.wav", .6),
        HIT("Hit1.wav", .8),
        WIN("Success1.wav", .7),
        LOSE("GameOver.wav", .7),
        CLICK("Accept.wav", .35);

        private final String path;
        private final double volume;

        Cue(String file, double volume) {
            this.path = DIR + file;
            this.volume = volume;
        }

        String path() {
            return path;
        }
    }

    private static final String DIR = "/pack/sounds/";
    static final String WAVES = DIR + "Wave.wav";
    static final String RAIN = DIR + "Rain.wav";

    private final Map<String, AudioClip> clips = new HashMap<>();
    private String wanted;          // the ambience that should be heard when not muted
    private AudioClip playing;
    private boolean muted;
    private boolean voices = true;  // the characters' own words when the monster hits

    /** A character's recording. These are real people's voices, so the files are private (git-ignored). */
    static String voicePath(String characterId) {
        return "/sprites/characters/" + characterId + ".wav";
    }

    /** True when at least one team recording is installed; without any, the game offers no voice switch. */
    static boolean hasVoices() {
        return CharacterSpecs.TEAM_IDS.stream().anyMatch(id -> Sounds.class.getResource(voicePath(id)) != null);
    }

    /** The clip for a resource, or null when it cannot be loaded. */
    static AudioClip load(String path) {
        try {
            URL url = Sounds.class.getResource(path);
            return url == null ? null : new AudioClip(url.toExternalForm());
        } catch (RuntimeException | LinkageError e) {
            return null;
        }
    }

    private AudioClip clip(String path) {
        if (!clips.containsKey(path)) {
            clips.put(path, load(path));    // a failure is remembered, not retried on every step
        }
        return clips.get(path);
    }

    void play(Cue cue) {
        if (muted) {
            return;
        }
        try {
            AudioClip c = clip(cue.path);
            if (c != null) {
                c.play(cue.volume);
            }
        } catch (RuntimeException | LinkageError e) {
            // silence
        }
    }

    /** Says the character's words; silent when muted, when voices are off or when there is no recording. */
    void voice(String characterId) {
        if (muted || !voices) {
            return;
        }
        try {
            AudioClip c = clip(voicePath(characterId));
            if (c != null) {
                c.stop();                 // never two copies of the same sentence on top of each other
                c.play(1.0);
            }
        } catch (RuntimeException | LinkageError e) {
            // silence
        }
    }

    boolean voicesOn() {
        return voices;
    }

    /** @return true when voices are now on; the other sounds are not affected */
    boolean toggleVoices() {
        voices = !voices;
        if (!voices) {
            CharacterSpecs.TEAM_IDS.forEach(id -> silence(clips.get(voicePath(id))));
        }
        return voices;
    }

    /** The looping background: rain, or else waves on the shore. Asking for the one already playing changes nothing. */
    void ambient(boolean raining) {
        String path = raining ? RAIN : WAVES;
        if (path.equals(wanted) && playing != null) {
            return;
        }
        silence(playing);
        playing = null;
        wanted = path;
        startAmbience();
    }

    private void startAmbience() {
        if (muted || wanted == null) {
            return;
        }
        try {
            AudioClip c = clip(wanted);
            if (c != null) {
                c.setCycleCount(AudioClip.INDEFINITE);
                c.play(wanted.equals(RAIN) ? .3 : .18);
                playing = c;
            }
        } catch (RuntimeException | LinkageError e) {
            // silence
        }
    }

    /** Stops everything, including the background loop. */
    void stopAll() {
        wanted = null;
        playing = null;
        clips.values().forEach(Sounds::silence);
    }

    /** @return true when sound is now off */
    boolean toggleMute() {
        muted = !muted;
        if (muted) {
            playing = null;
            clips.values().forEach(Sounds::silence);
        } else {
            startAmbience();
        }
        return muted;
    }

    private static void silence(AudioClip c) {
        if (c == null) {
            return;
        }
        try {
            c.stop();
        } catch (RuntimeException | LinkageError e) {
            // already silent
        }
    }
}
