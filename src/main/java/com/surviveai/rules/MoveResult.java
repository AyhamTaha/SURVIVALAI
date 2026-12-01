package com.surviveai.rules;

/** Outcome of one move attempt. */
public enum MoveResult {
    /** The player moved one cell. */
    MOVED,
    /** Target cell is a wall or outside the map; nothing changed. */
    BLOCKED,
    /** The game already ended; nothing changed. */
    GAME_OVER
}
