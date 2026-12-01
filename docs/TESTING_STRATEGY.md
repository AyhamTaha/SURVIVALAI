# Testing Strategy

JUnit 5 via `.\mvnw.cmd test`. Algorithm/model/rules tests are plain Java (no JavaFX). UI checked manually with a documented checklist.

## Algorithm tests (each algorithm)
valid path; no path; blocked start; blocked goal; start = goal; empty/malformed map; boundaries; multiple paths; equal-cost paths (deterministic tie-break); not-found still reports explored nodes.

## Cross-algorithm properties
BFS and A* path lengths equal on every test map; DFS/Greedy paths valid (adjacent, no walls) but possibly longer; A* expands ≤ BFS nodes on open maps (property checked, not assumed); Manhattan heuristic admissible/consistent on sample maps.

## Rules tests
energy decrease, food restore and cap, win/lose transitions, collision with walls.

## Benchmarks
Same maps for all algorithms, warm-up runs, median of N, recording disabled. Results are only ever reported from real runs.

## Current status
174 tests passing (`.mvnw.cmd -B test`, BUILD SUCCESS, verified 2026-12-01): search (shared contract test x 4 algorithms, BFS/DFS/Greedy/A* specifics, seeded random cross-check), heuristic, model, map loader, rules and energy, playback, metrics, levels (incl. playable levels), pixel sheets, characters, and the visual layer (island generator solvability, painters, camera, animator, character painter incl. beard-below-eyes check). JavaFX views (App, GameView, renderers) are verified manually with screenshots of the running game, not unit tests.
