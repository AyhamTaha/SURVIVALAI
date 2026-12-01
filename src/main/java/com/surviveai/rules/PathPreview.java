package com.surviveai.rules;

/**
 * Predicted result of following a path with the current rules, computed on a copy of the game.
 *
 * @param status     WON, LOST, or PLAYING if the path ended without reaching the exit or running out of energy
 * @param movesMade  successful moves before the outcome
 * @param energyLeft energy at the end
 */
public record PathPreview(GameStatus status, int movesMade, int energyLeft) {
}
