package com.surviveai.ui;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.media.AudioClip;

/**
 * Effects and ambience from the CC0 pack. Sound is decoration: a missing file, an unreadable file or a machine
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
