package com.surviveai.rules;

/** Lifecycle of a run: PLAYING until the exit is reached (WON) or energy runs out away from the exit (LOST). */
public enum GameStatus {
    PLAYING, WON, LOST
}
