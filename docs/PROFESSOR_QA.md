# Likely professor questions and honest answers

**1. Which algorithms did you implement and how?** BFS (FIFO queue), DFS (explicit stack, iterative), Greedy Best-First (priority queue on h), A* (priority queue on f=g+h with best-g map). All hand-written in `com.surviveai.search`; no library. They share one interface and one `SearchProblem`.

**2. Are they complete / optimal?** On this finite grid with a visited set all four are complete. BFS and A* are optimal for unit cost; DFS and Greedy are not. Measured: DFS +34 and +74 extra moves on levels 2 and 3, Greedy +2 and +8.

**3. Why is Manhattan distance a valid heuristic?** With 4-directional unit-cost moves it never overestimates (admissible) and satisfies h(a) ≤ 1 + h(b) for neighbours (consistent), so A* is optimal and never re-expands a node. Unit-tested.

**4. Why does A\* expand fewer cells than BFS but not always much fewer?** The heuristic steers it toward the exit; on open maps 105 vs 149 and 235 vs 325 cells. On the corridor maze there is basically one route so the saving is small (86 vs 94).

**5. How do you make the comparison fair?** Same map, same start/goal, same neighbour order (Up, Right, Down, Left), unit cost, goal test on expansion, ties broken by insertion order. Timing runs with step recording off, 10 warm-up runs discarded, median of 31.

**6. Can you trust the times?** Only roughly: microseconds, one machine, JIT and GC noise (two runs differed by about 2x). The expanded-cell counts and path lengths are exact and repeatable, so we rely on those.

**7. What about energy and food?** The planners search on position only and minimise moves. The game engine applies energy and food while the hero walks, and a preview tells whether the path survives. A shortest path can therefore fail (e.g. level 1 with start energy 29). Resource-aware planning would make the state (x, y, energy, food eaten): 110 → 4,510 → 72,160 states on level 1, exponential in the number of food items. We discussed it and decided not to build it; the code is generic over the state type so it could be added.

**8. Does the art affect the AI?** No. Logic works on `GameMap`; `TerrainMap` and renderers are derived views. Water and obstacles are walls, bushes are food. A test checks the island is solvable and a BFS path is survivable.

**9. How is the code tested?** 174 JUnit 5 tests: contract tests run on all four algorithms, hand-traced BFS/DFS examples, a seeded random cross-check (BFS and A* lengths agree), rules, playback, metrics, levels, painters, camera. JavaFX screens were checked manually with screenshots; there are no automated UI tests.

**10. What are the limitations?** Position-only planning; 4 levels (3 text maps + 1 generated island); small sprites limit likeness; unused prototype classes still in the repo; no sound; no automated UI tests; timings indicative only.

**11. Where do character photos go?** Kept local and git-ignored; code holds only generic style options, so the public repo contains no photos or personal sprites.

**12. Was AI used to build it?** Claude Code assisted with implementation under the owner's direction; every algorithm and rule is explained in `docs/` and the owner reviews and can explain them. State this openly if asked.
