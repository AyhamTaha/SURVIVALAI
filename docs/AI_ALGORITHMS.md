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

Project conventions (apply to all four algorithms):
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
