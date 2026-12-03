package com.surviveai.rules;

/** Rating of a finished run, compared with the shortest possible route (which BFS finds). */
public final class Stars {
    private Stars() {}

    /** 0 if the run was not won; 3 for a shortest route; 2 within 25% of it; otherwise 1. */
    public static int of(GameStatus status, int moves, int shortest) {
        if (status != GameStatus.WON) {
            return 0;
        }
        if (moves <= shortest) {
            return 3;
        }
        return moves <= shortest * 1.25 ? 2 : 1;
    }
}
