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
145 tests passing (pixel sheets and shipped sprite files, characters, levels, benchmark runner, map loader, game map, direction, game engine, energy rules, heuristic, shared contract test x 4 algorithms, BFS/DFS/Greedy/A* specifics, seeded random cross-check, playback, smoke). JavaFX UI (AiPanel, App, renderer) is verified manually with screenshots, not by unit tests. Algorithm tests begin in Milestone 4.
