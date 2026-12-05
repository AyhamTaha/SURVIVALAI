package com.surviveai.rules;

/** Why a run was lost, in one or two sentences built only from what really happened. */
public final class LossReason {
    private LossReason() {}

    /**
     * @param moves     moves made in the lost run
     * @param shortest  moves of a shortest route from the start to the exit
     * @param hits      times the monster touched the walker
     * @param monsterOn whether the monster was on the island
     */
    public static String of(int moves, int shortest, int hits, boolean monsterOn) {
        if (hits > 0) {
            String touched = hits == 1 ? "once (-" + EnemyController.DAMAGE + " energy)"
                    : hits + " times (-" + EnemyController.DAMAGE + " energy each)";
            return "The monster touched you " + touched + ". The walk took " + moves + " moves; the shortest route needs " + shortest + ".";
        }
        if (moves <= shortest) {
            return "Energy ran out after " + moves + " moves; the exit needs at least " + shortest + ". Pick up food on the way.";
        }
        if (monsterOn) {
            return "With the monster around, the walk took " + moves + " moves; the shortest route needs " + shortest + ". Every move costs energy.";
        }
        return "This route took " + moves + " moves; the shortest needs " + shortest + ". Every move costs energy.";
    }
}
