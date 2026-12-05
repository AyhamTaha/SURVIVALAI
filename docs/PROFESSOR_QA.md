# Likely professor questions and honest answers

**1. Which algorithms did you implement and how?** BFS (FIFO queue), DFS (explicit stack, iterative), Greedy Best-First (priority queue on h), A* (priority queue on f=g+h with best-g map), and IDS (depth-limited DFS repeated with limit 0, 1, 2, ...). All hand-written in `com.surviveai.search`; no library. They share one interface and one `SearchProblem`.

**2. Are they complete / optimal?** On this finite grid all five are complete. BFS, A* and IDS are optimal for unit cost; DFS and Greedy are not. Measured: DFS +34 and +74 extra moves on levels 2 and 3, Greedy +2 and +8.

**3. Why is Manhattan distance a valid heuristic?** With 4-directional unit-cost moves it never overestimates (admissible) and satisfies h(a) ≤ 1 + h(b) for neighbours (consistent), so A* is optimal and never re-expands a node. Unit-tested.

**4. Why does A\* expand fewer cells than BFS but not always much fewer?** The heuristic steers it toward the exit; on open maps 105 vs 149 and 235 vs 325 cells. On the corridor maze there is basically one route so the saving is small (86 vs 94).

**5. How do you make the comparison fair?** Same map, same start/goal, same neighbour order (Up, Right, Down, Left), unit cost, goal test on expansion, ties broken by insertion order. Timing runs with step recording off, 10 warm-up runs discarded, median of 31.

**6. Can you trust the times?** Only roughly: microseconds, one machine, JIT and GC noise (two runs differed by about 2x). The expanded-cell counts and path lengths are exact and repeatable, so we rely on those.

**7. What about energy and food?** The planners search on position only and minimise moves. The game engine applies energy and food while the hero walks, and a preview tells whether the path survives. A shortest path can therefore fail (e.g. level 1 with start energy 29). Resource-aware planning would make the state (x, y, energy, food eaten): 110 → 4,510 → 72,160 states on level 1, exponential in the number of food items. We discussed it and decided not to build it; the code is generic over the state type so it could be added.

**8. Does the art affect the AI?** No. Logic works on `GameMap`; `TerrainMap` and renderers are derived views. Water and obstacles are walls, bushes are food. A test checks the island is solvable and a BFS path is survivable.

**9. How is the code tested?** 267 JUnit 5 tests: contract tests run on all five algorithms, hand-traced BFS/DFS examples, a seeded random cross-check (BFS, A* and IDS lengths agree), rules, monster rules and replanning (including a corridor with no safe route, and an A* agent escaping level 4), narration (the path it rebuilds equals the algorithm's path), playback, metrics, levels, painters, camera. JavaFX screens were checked with off-screen screenshots; there are no automated UI tests.

**10. What are the limitations?** Position-only planning (energy and food are not part of the search); the monster is not predicted; with the monster on, level 2 is very hard (the AI Agent loses with all four, although a winning route exists); 4 levels (3 text maps + 1 generated island); heroes are stylised game characters, so likeness is limited; no music (the art pack's music is OGG, which JavaFX cannot play); some unused prototype classes remain; no automated UI tests; timings are indicative only.

**11. Where do character photos go?** Kept local and git-ignored; code holds only generic style options, so the public repo contains no photos or personal sprites.

**12. Was AI used to build it?** Claude Code assisted with implementation under the owner's direction; every algorithm and rule is explained in `docs/` and the owner reviews and can explain them. State this openly if asked.

**13. How does the monster work, and is the robot's behaviour optimal?** The monster is turn based and deterministic: after every second move it takes one step along an A* shortest path to where the walker is; a touch costs 15 energy and stuns it for 3 turns. When it moves, the walking agent searches again with its chosen algorithm, first with the monster's cell and its four neighbours removed from the moves; if no route is left it searches the plain map and says "No safe route. Taking the risk." This is **replanning on a changing map**. It does not predict the monster and it is **not optimal** against it; doing that would be adversarial search (for example Minimax), which is deliberately not part of this project.

**14. Where do the numbers in the speech bubble come from?** The search records which cells it added to its frontier and which it expanded. `SearchNarrator` rebuilds each cell's parent from those events (the cell was reached through the cell expanded just before it was added; if it was added more than once, DFS and A* use the latest addition and Greedy the earliest, while BFS adds a cell only once), so g is the length of that parent chain; h is the Manhattan distance from the problem; f = g + h. The search classes were not changed for this, and a test checks that the rebuilt path equals the path the algorithm returned, from every cell of every level and on random maps.

**15. Where does the art come from?** Terrain, objects, monster, robot, font and sounds are from the Ninja Adventure Asset Pack by Pixel-boy and AAA, released under CC0 1.0 (licence in `src/main/resources/pack/`). The heroes and portraits are drawn by our own code; the team's versions are defined in local files that are not in the repository, and no photo pixels are used.

**16. How does your IDS work, and why does it expand so many more cells?** It runs a depth-limited DFS (explicit stack, order Up, Right, Down, Left) with limit 0, then 1, then 2, and so on, forgetting everything between limits. The first limit that reaches the exit is the length of a shortest path. Inside one limit a cell is expanded again only if it is reached by a strictly shorter route, so a long early visit cannot block a short one. It stops with "no path" when a limit cuts nothing off. Every expansion over all limits is counted: 1999 against BFS's 94 on level 1, and 36258 against 325 on level 3. What it buys is a depth-first stack that is small compared with BFS's frontier on large branching problems; on our small grids BFS is clearly the better choice.

**17. Why does the IDS replay move so fast?** A replay with more than 400 expansions is played proportionally faster so it takes about 40 seconds at the default speed. Step still advances one expansion at a time. The other algorithms never exceed 400 on our levels.
