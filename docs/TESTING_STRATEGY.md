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
56 tests passing (map loader, game map, game engine, BFS/DFS contract + specific tests, smoke). The contract test is parameterized over algorithms; Greedy and A* are added to its `algorithms()` list in Milestone 5. Algorithm tests begin in Milestone 4.
