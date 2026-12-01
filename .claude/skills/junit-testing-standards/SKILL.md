---
name: junit-testing-standards
description: Testing rules for SURVIVE: AI (JUnit 5). Use when adding or running tests.
---

- JUnit 5 in `src/test/java/com/surviveai/...`, mirroring main packages. No JavaFX in algorithm/rules tests.
- Cover: valid path, no path, blocked start/goal, start==goal, malformed/empty map, boundaries, multiple and equal-cost paths, heuristic admissibility/consistency, energy/food rules, state transitions.
- Cross-check: BFS and A* path lengths must match; DFS/Greedy paths must be valid but may be longer.
- Run `.\mvnw.cmd test` (JDK 21 on PATH) after each feature; report real output only; never skip or hide failing tests.
- Test maps are small inline text grids so the expected result is checkable by hand.
