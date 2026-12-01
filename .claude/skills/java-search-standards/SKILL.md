---
name: java-search-standards
description: Conventions for implementing and verifying BFS/DFS/Greedy/A* in SURVIVE: AI. Use when writing or reviewing anything in com.surviveai.search or heuristic.
---

- Pure Java: no JavaFX imports in `search/`, `heuristic/`, `model/`.
- All algorithms implement `SearchAlgorithm` and consume a `SearchProblem<Position>`; return `SearchResult` (found, path, expansion order, nodes expanded, path length, nanoTime, optional `SearchStep` list).
- Neighbor order Up, Right, Down, Left; unit cost; ties broken by insertion order.
- BFS: `ArrayDeque` queue + visited set. DFS: explicit stack, no recursion. Greedy: `PriorityQueue` by h. A*: `PriorityQueue` by g+h with best-g map.
- Heuristic: Manhattan; keep admissibility/consistency tests.
- Handle blocked/out-of-bounds start/goal, start == goal, unreachable goal without exceptions.
- Never describe DFS or Greedy as optimal. Never invent benchmark numbers.
- Each algorithm change needs unit tests and an update to `docs/AI_ALGORITHMS.md`.
