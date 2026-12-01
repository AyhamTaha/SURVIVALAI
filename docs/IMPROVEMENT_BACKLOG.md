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
| 8 | Resource-aware planning (state = position+energy+food) | Optional | Interesting AI depth; fixes the case where the shortest path is not survivable (level 1 with start energy 29) | Medium for (position, energy); High for the full food mask (72,160 states on level 1, exponential in food count) — explanation in `docs/AI_ALGORITHMS.md` | Owner approval (explanation delivered in M7) | **Declined by owner 2026-12-01 (keep position-only planning; limitation documented, "Energy check" preview shown instead)** | Won't do (revisit only if time remains) |
| 9 | Add open/loopy maps (rooms, several routes, dead ends) alongside the maze-like level 1 | Recommended (needed for a meaningful BFS/DFS/Greedy/A* comparison) | Level 1 shows DFS = BFS path length (observed in M4) | Low | Map files only | Within scope (maps are data) | Done in M8 (levels 2 and 3) |
| 10 | **AI visualization panel inside the game screen** (explored nodes, current node, final path, nodes/path-length metrics, step/step-back/run/pause/reset, optional walk-path) | Owner requirement (2026-12-01) — Recommended→Essential for the demo | Core of the professor demonstration; reuses existing `SearchResult` steps | Medium (~4 new classes, 2 edited, no algorithm changes) | `SearchResult` steps (done); design in `docs/DESIGN_PROPOSAL.md` §6–7 | Requested by owner; details in proposal awaiting approval | Done in M6 (core panel; comparison table still M8) |
| 11 | Final polished visual identity (pixel-art survival look, character sprites from team references, modern HUD) | Owner requirement | Core identity of the game | High | Approved design proposal, asset spec | **Approved 2026-12-01: art direction A (pixel art), stylised heroes, sprites kept out of git** | M9 part 1 done (tiles + Ayham slice), rest after review |
| — | RL / Minimax / GA / networking / heavy effects | Avoid | — | — | — | — | Rejected |
