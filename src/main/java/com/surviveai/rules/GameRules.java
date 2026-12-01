package com.surviveai.rules;

/**
 * Tunable numbers of the survival rules (all deterministic).
 *
 * @param maxEnergy   energy can never exceed this
 * @param startEnergy energy at the start of a run (1..maxEnergy)
 * @param moveCost    energy spent by every successful move
 * @param foodRestore energy gained by eating a food item (each food item can be eaten once per run)
 */
public record GameRules(int maxEnergy, int startEnergy, int moveCost, int foodRestore) {

    public GameRules {
        if (maxEnergy <= 0) {
            throw new IllegalArgumentException("maxEnergy must be positive");
        }
        if (startEnergy <= 0 || startEnergy > maxEnergy) {
            throw new IllegalArgumentException("startEnergy must be in 1..maxEnergy");
        }
        if (moveCost <= 0) {
            throw new IllegalArgumentException("moveCost must be positive");
        }
        if (foodRestore < 0) {
            throw new IllegalArgumentException("foodRestore must not be negative");
        }
    }

    /**
     * Level 1 defaults: its shortest path is 40 moves and passes one food item (at move 24), so with
     * start 30 and +10 per food the shortest path is survivable with exactly 0 energy to spare.
     */
    public static GameRules defaults() {
        return new GameRules(40, 30, 1, 10);
    }
}
