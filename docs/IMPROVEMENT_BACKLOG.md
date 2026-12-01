# Improvement Backlog

Approval status: **Pending** = awaiting owner decision. Nothing below is implemented yet.

| # | Idea | Class | Benefit | Complexity | Dependencies | Approval | Status |
|---|---|---|---|---|---|---|---|
| 1 | Deterministic tie-breaking + same-map benchmarking + map validation | Essential | Correct, reproducible comparison | Low | — | Within scope | Planned (M2–M5, M8) |
| 2 | Text-file map loader (multiple levels) | Recommended | Easy testing, many levels | Low (~0.5 day) | M2 | Implemented in M2 as the loader the milestone needed (more levels still to add) | Done (loader) |
| 3 | Seeded random solvable-map generator | Recommended | Reproducible benchmarks on many maps | Low–Med | #2 | Pending | Not started |
| 4 | Comparison table + bar chart | Recommended | Clear demo of results | Medium | M8 | Pending | Not started |
| 5 | Explain panel (frontier/queue view per step) | Recommended | Strong teaching value | Medium | M6 | Pending | Not started |
| 6 | Terrain costs + Dijkstra/UCS | Optional | Shows A* vs BFS differences | Medium; scope change | — | Pending | Not started |
| 7 | Human-vs-AI race, hazards/enemies, sound | Optional | Fun factor | Med–High | MVP done | Pending | Not started |
| 8 | Resource-aware planning (state = position+energy+food) | Optional | Interesting AI depth | High; state-space blow-up | Approval + explanation first | Pending | Not started |
| 9 | Add open/loopy maps (rooms, several routes, dead ends) alongside the maze-like level 1 | Recommended (needed for a meaningful BFS/DFS/Greedy/A* comparison) | Level 1 shows DFS = BFS path length (observed in M4) | Low | Map files only | Within scope (maps are data) | Planned for M8 |
| — | RL / Minimax / GA / networking / heavy effects | Avoid | — | — | — | — | Rejected |
