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

Greedy Best-First and A* traces and results: added in Milestone 5.
