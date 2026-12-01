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

Worked traces and benchmark results will be added once implemented and run (none exist yet).
