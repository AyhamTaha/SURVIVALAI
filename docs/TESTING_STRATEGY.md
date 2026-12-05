# Testing Strategy

JUnit 5 via `.\mvnw.cmd test`. Algorithm/model/rules tests are plain Java (no JavaFX). UI checked manually with `docs/MANUAL_CHECKLIST.md`.

## Algorithm tests (each algorithm)
valid path; no path; blocked start; blocked goal; start = goal; empty/malformed map; boundaries; multiple paths; equal-cost paths (deterministic tie-break); not-found still reports explored nodes.

## Cross-algorithm properties
BFS, A* and IDS path lengths equal on every test map; DFS/Greedy paths valid (adjacent, no walls) but possibly longer; A* expands ≤ BFS nodes on open maps (property checked, not assumed); Manhattan heuristic admissible/consistent on sample maps.

## Rules tests
energy decrease, food restore and cap, win/lose transitions, collision with walls.

## Benchmarks
Same maps for all algorithms, warm-up runs, median of N, recording disabled. Results are only ever reported from real runs.

## Current status
230 tests passing (`.\mvnw.cmd -B clean test`, verified 2026-12-03): search (shared contract x 4, specifics, seeded random cross-check), heuristic, model, map loader, rules and energy, monster rules / spawn / replanning, stars, playback, narrator, agent states, metrics, levels, pack loading and terrain, painters, camera, animator, heroes, effect maths, sound files and silent failure. JavaFX views are checked with a local off-screen harness (screenshots and simulated key events), not unit tests; sound was not checked by ear.
