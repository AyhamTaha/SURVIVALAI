# AI Algorithms (design — implementation in Milestones 4–5)

Common rules: grid graph, 4-directional moves, neighbor order Up/Right/Down/Left, unit step cost, same map for every algorithm. Metrics: nodes expanded, path length, time.

| Algorithm | Data structure | Complete | Optimal (unit cost) | Notes |
|---|---|---|---|---|
| BFS | FIFO queue (`ArrayDeque`) + visited set | Yes (finite grid) | Yes | Explores by layers; O(b^d) time/space |
| DFS | LIFO stack (`ArrayDeque`) + visited set | Yes with visited set on finite grid | **No** — path can be much longer | Low memory; path depends on neighbor order |
| Greedy Best-First | `PriorityQueue` ordered by h(n) | Yes with visited set (finite) | **No** | Fast but can be misled by walls |
| A* | `PriorityQueue` ordered by f=g+h, best-g map | Yes | **Yes** with admissible heuristic | Manhattan is admissible and consistent on this grid |

Heuristic: Manhattan distance |x1−x2|+|y1−y2|. Admissible (never overestimates with 4-dir unit cost) and consistent, so A* is optimal and never needs re-expansion. This will be unit-tested.

Tie-breaking (to be fixed and tested): priority queues break equal keys by insertion order for reproducibility.

Edge cases to handle: unreachable goal (returns not-found, explored set still reported), blocked start/goal, start = goal (path of length 0), out-of-bounds, malformed maps.

## Implemented so far (Milestone 4): BFS and DFS
Code: `com.surviveai.search` — `SearchProblem<S>` (start, isGoal, neighbors, isTraversable, stepCost), `SearchAlgorithm`, `SearchResult` (found, path, explored order, steps, elapsedNanos, `nodesExpanded()`, `pathLength()`), `BreadthFirstSearch`, `DepthFirstSearch`, `GridSearchProblem` (adapts `GameMap`).

Project conventions (apply to all algorithms):
- Goal test when a node is **expanded** (removed from the frontier). `nodesExpanded` counts every expanded node, goal included.
- Not found → `found=false`, empty path, `pathLength=-1`. A blocked or out-of-bounds **start** returns immediately with 0 expansions. A blocked/out-of-bounds **goal** is simply never reached, so the reachable region is explored first (an uninformed search cannot know better).
- Recording steps for visualization is optional (`recordSteps`) so benchmarks can run without it.

### Worked trace — BFS (open 3x3 grid, start (0,0), goal (2,2); coordinates are (x,y))
Neighbor order UP, RIGHT, DOWN, LEFT; queue shown front→back.
| Expanded | Queue after |
|---|---|
| (0,0) | (1,0) (0,1) |
| (1,0) | (0,1) (2,0) (1,1) |
| (0,1) | (2,0) (1,1) (0,2) |
| (2,0) | (1,1) (0,2) (2,1) |
| (1,1) | (0,2) (2,1) (1,2) |
| (0,2) | (2,1) (1,2) |
| (2,1) | (1,2) (2,2) |
| (1,2) | (2,2) |
| (2,2) = goal | — |
Path via parents: (0,0)→(1,0)→(2,0)→(2,1)→(2,2), 4 moves. Several equally short paths exist; the fixed neighbor order picks this one. This exact trace is asserted in `BreadthFirstSearchTest`.

### Worked trace — DFS (same grid, goal (0,2); shortest path is 2 moves)
Expansion order: (0,0), (1,0), (2,0), (2,1), (2,2), (1,2), (1,1), (0,1), (0,2). DFS goes right, then down, wraps around the grid and arrives at the goal with an **8-move** path although 2 moves suffice. Asserted in `DepthFirstSearchTest`.

### Complexity
Both: time O(V+E), space O(V) on a grid (V cells, E ≤ 4V). BFS frontier can hold a whole layer; DFS stack holds at most the pushed unexpanded neighbors (iterative, no recursion).

### Real numbers observed on level 1 (one run each, 20x13 map, Manhattan start→exit = 26)
BFS: path 40 moves, 94 nodes expanded. DFS: path 40 moves, 46 nodes expanded. Level 1 is nearly a perfect maze (essentially one route), so it does **not** show DFS being non-optimal; DFS only expands fewer nodes here by luck of neighbor order. Open/loopy maps are needed for a meaningful comparison (see IMPROVEMENT_BACKLOG #9). Timing benchmarks are not reported yet (Milestone 8).

## Iterative Deepening Search (added 2026-12-05)
`IterativeDeepeningSearch`: depth-limited DFS with an explicit stack, repeated with limit 0, 1, 2, ...; bookkeeping is
reset for every limit. Within one limit a state is expanded again only when reached by a strictly shorter route. It
reports "not found" when an iteration cuts nothing off. Complete on finite graphs; optimal with unit costs. Expansions
are counted over all limits. Trace on the corridor `S.E`: limit 0 expands S; limit 1 expands S, (1,0); limit 2 expands
S, (1,0), E: 6 expansions, path 2 moves (asserted in `IterativeDeepeningSearchTest`).

Measured 2026-12-05 (same command as below): level 1: 40 moves, 1999 expansions, 1.57 ms median; level 2: 28 moves,
6260, 9.28 ms; level 3: 40 moves, 36258, 16.93 ms. BFS on the same run: 449, 258 and 347 us.

## Benchmark results (Milestone 8) — real measurements
Produced by `java -cp target/classes com.surviveai.metrics.BenchmarkCli` (Java 21.0.13, Windows 11, 4 processors) on 2026-12-01. Same problem (map start → exit) for all four algorithms, recording off, median of 31 runs after 10 discarded warm-up runs. **Path and expanded counts are exact and repeatable; times are single-run-session microsecond measurements and vary from run to run (they differed by about 2x between the CLI run below and the in-game results window), so use them only as indicative.**

| Level | Algo | Path | Extra moves | Cells expanded | Median time | Shortest guaranteed |
|---|---|---|---|---|---|---|
| 1 Maze 20x13 | BFS | 40 | +0 | 94 | 438 us | yes |
| | DFS | 40 | +0 | 46 | 143 us | no |
| | Greedy | 40 | +0 | 68 | 202 us | no |
| | A* | 40 | +0 | 86 | 210 us | yes |
| 2 Open field 22x12 | BFS | 28 | +0 | 149 | 286 us | yes |
| | DFS | 62 | +34 | 72 | 171 us | no |
| | Greedy | 30 | +2 | 31 | 114 us | no |
| | A* | 28 | +0 | 105 | 236 us | yes |
| 3 Wide field 30x16 | BFS | 40 | +0 | 325 | 393 us | yes |
| | DFS | 114 | +74 | 129 | 207 us | no |
| | Greedy | 48 | +8 | 55 | 100 us | no |
| | A* | 40 | +0 | 235 | 256 us | yes |

What this shows (and what it does not):
- BFS and A* always return the shortest path (extra moves +0 everywhere). A* expands fewer cells than BFS on the open levels (105 vs 149, 235 vs 325) because the heuristic steers it toward the exit; on the corridor maze the saving is small (86 vs 94).
- DFS expands few cells but its path can be far from shortest (+34 and +74 moves): it is complete, not optimal.
- Greedy expands the fewest cells on open levels but is not guaranteed shortest (+2, +8).
- Do not over-read the times: microseconds, one machine, JIT/GC noise. The cell counts are the reliable comparison.
- Levels 2 and 3 were generated with a seeded random generator (seeds 26 and 16, wall densities 22% and 18%) and selected because the algorithms visibly differ; level 1 is hand-designed. Both are plain text maps in `src/main/resources/maps/`.
- In-game energy check (Level 3, energy 46/60): BFS and A* survive with 16 left, Greedy survives with 18 left (its longer path passes more food), DFS runs out of energy after 76 moves. Shortest path is not automatically the best survival path (see the state-space section below).

## Energy and food vs. the search (state-space explanation — Milestone 7)
**What is implemented:** the four algorithms plan on the *position only*. State = (x, y); there are 110 walkable cells on level 1. The planner minimises number of moves and knows nothing about energy or food. The game rules (`GameEngine`) then apply energy drain and food pickup while the character follows the path, and `GameEngine.preview(path)` predicts the outcome ("survives, E left at exit" / "runs out after k moves"). This is *ordinary shortest-path search*, not resource-aware planning.

**Why it can fail:** a shortest path is not necessarily survivable. On level 1 the shortest path is 40 moves and passes one food (move 24); with the default rules (start 30, +10 per food, 1 per move) it survives with exactly 0 energy; start 29 loses at move 39 (tests: `EnergyRulesTest`).

**What resource-aware planning would change (NOT implemented — needs owner approval):** energy and eaten food become part of the state, because the same cell can be a good or a bad place to be depending on them and because food can be eaten only once.
| Planner state | Formula | Level 1 count |
|---|---|---|
| Position only (implemented) | cells | 110 |
| Position + energy | cells x (maxEnergy+1) | 110 x 41 = 4,510 |
| Position + energy + which food eaten | cells x (maxEnergy+1) x 2^F | 110 x 41 x 2^4 = 72,160 |
The last factor is exponential in the number of food items F (20 food items would multiply by about a million), so it is fine for level 1 but must be bounded for big maps. Optimal planning would be BFS/A* over this larger state space (Manhattan distance stays admissible, so A* stays optimal); the search code is already generic over the state type (`SearchProblem<S>`), so only a new state class and problem adapter would be needed, not new algorithms. Alternatives: (a) plan on position only and just warn (current), (b) plan on (position, energy) treating food as renewable (simpler, but not faithful to the rules), (c) full state with food mask (faithful, exponential in F).
Owner decision (2026-12-01): keep position-only planning; resource-aware planning is not built (IMPROVEMENT_BACKLOG #8). The limitation is intentional and is explained to the professor with the numbers above.

## Implemented in Milestone 5: Heuristic, Greedy Best-First, A*
Code: `heuristic/Heuristic<S>`, `heuristic/ManhattanHeuristic`; `SearchProblem.heuristic(state)` (default 0 = uninformed; `GridSearchProblem` returns Manhattan distance to its goal, replaceable via constructor); `GreedyBestFirstSearch`, `AStarSearch`, package-private `QueueEntry` (priority, then insertion sequence → deterministic ties).

**Heuristic:** h(n) = |x−xg| + |y−yg|. On a 4-directional unit-cost grid each move changes h by exactly 1, so h(a) ≤ 1 + h(b) (**consistent**) and h(goal) = 0, which implies **admissible**; walls only lengthen real paths. Verified by `ManhattanHeuristicTest` on every reachable cell of level 1 (admissible vs BFS true distance; consistent on every move).

| | Greedy Best-First | A* |
|---|---|---|
| Priority | h(n) only | f(n) = g(n) + h(n) |
| Structure | `PriorityQueue` + closed set | `PriorityQueue` + best-g `HashMap` |
| Complete | Yes (finite graph, closed set) | Yes |
| Optimal | **No** | **Yes** (admissible h) |
| Time | O(V log V) | O(V log V) |
Why A* skips stale entries: a state can be queued more than once; an entry whose g is worse than the best known g for that state is ignored when popped. With a consistent h no state is expanded twice.

### Worked trace (3x7 open grid, start (0,0), goal (2,0))
A*: f(0,0)=0+2; expand (0,0) → push (1,0) f=1+1=2, (0,1) f=1+3=4; expand (1,0) (f=2) → push (2,0) f=2+0=2, (1,1) f=2+2=4; expand (2,0) = goal. Expanded 3 nodes: (0,0),(1,0),(2,0). Greedy expands the same 3. BFS must also expand (0,1) first → 4 nodes. Asserted in `InformedSearchTest`.

### Empirical evidence (real, from `AlgorithmComparisonPropertyTest`, seed 20261201)
400 random maps (6–15 x 6–15, 28% walls, start top-left, goal bottom-right): 220 solvable. All four algorithms agree on solvability; A* length = BFS length on all 220; DFS path longer than the shortest on 190 of 220; Greedy longer on 92 of 220; DFS/Greedy never shorter. This is a correctness experiment, not a performance benchmark.

### Level 1, single run (path length / nodes expanded)
BFS 40 / 94 · DFS 40 / 46 · Greedy 40 / 68 · A* 40 / 86. Level 1 is nearly a maze with one route, so all find the same 40-move path, and uninformed DFS expands the fewest by luck of neighbor order. Informed searches do not shine on corridor mazes; open/loopy maps will show the differences (backlog #9, Milestone 8). Timing is not reported yet.

## Explaining a search (narration)
`playback/SearchNarrator` turns the recorded `SearchStep`s into sentences. A cell added to the frontier right after cell p was expanded has p as its parent; when a cell is added more than once before it is expanded, the addition the algorithm really takes from its frontier counts: the latest for DFS and A*, the earliest for Greedy (BFS adds each cell once). g is the length of the parent chain and h is the problem's heuristic. Nothing in `search/` changes; `SearchNarratorTest` checks the rebuilt path against the algorithm's path from every cell of every level and on seeded random maps.

## The monster and replanning
`rules/EnemyController` chases with A* (one step every second move). `rules/SafePlanner` runs the chosen algorithm on the same grid with the monster's cell and its 4 neighbours not offered as moves (start and goal always stay); if that finds nothing it searches the plain grid and reports it. Each replan is an independent search. Guarantees therefore hold only for the grid given to that search: BFS and A* return a shortest route among those that avoid the current zone, not a best strategy against a moving opponent. The preview shown for keys 1-4 and the comparison screen ignore the monster.
