package com.surviveai.playback;

/**
 * Who is allowed to do what after an algorithm is picked: search first, then walk. The AI Agent walks by itself;
 * a human player is asked to confirm with Enter. Pure Java, so every transition is unit-tested.
 */
public final class AgentController {

    public enum State { IDLE, SEARCHING, READY, WALKING }

    private static final int ALGORITHMS = 4;

    private final boolean autoWalk;
    private State state = State.IDLE;
    private int algorithm = -1;

    public AgentController(boolean autoWalk) {
        this.autoWalk = autoWalk;
    }

    public State state() {
        return state;
    }

    /** The AI Agent walks only along a path an algorithm found; a player's hero also obeys the move keys. */
    public boolean acceptsMoveKeys() {
        return !autoWalk;
    }

    /** Index of the last chosen algorithm, or -1 if none was chosen yet. */
    public int algorithm() {
        return algorithm;
    }

    /** Starts a search with algorithm 0..3; refused once the game is over. */
    public boolean choose(int index, boolean gameOver) {
        if (gameOver || index < 0 || index >= ALGORITHMS) {
            return false;
        }
        algorithm = index;
        state = State.SEARCHING;
        return true;
    }

    /**
     * Another algorithm was picked without starting it (the panel's list). A plan or walk made with the previous one
     * stops, so the walker never mixes two brains.
     *
     * @return true when there was something to stop
     */
    public boolean brainChanged(int index) {
        if (index == algorithm || index < 0 || index >= ALGORITHMS) {
            return false;
        }
        boolean active = state != State.IDLE;
        algorithm = index;
        state = State.IDLE;
        return active;
    }

    public void searchFinished(boolean found) {
        if (state == State.SEARCHING) {
            state = !found ? State.IDLE : autoWalk ? State.WALKING : State.READY;
        }
    }

    /** The player accepts the found path. */
    public boolean enter() {
        if (state != State.READY) {
            return false;
        }
        state = State.WALKING;
        return true;
    }

    /** Anything that takes control back: a move key, a reset, another level, the end of the game. */
    public void cancel() {
        state = State.IDLE;
    }

    public void arrived() {
        if (state == State.WALKING) {
            state = State.IDLE;
        }
    }
}
