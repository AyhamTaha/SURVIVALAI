# Project Plan

**MVP:** start menu, grid map with walls/start/exit/food, manual movement, AI mode with BFS/DFS/IDS/A* and Greedy, search visualization (explored + path), run/pause/step/reset, energy, results/comparison screen.

**Mandatory vs optional:** algorithms, visualization, metrics, tests = mandatory. Map generator, explain panel, hazards, human-vs-AI, sound = optional (see IMPROVEMENT_BACKLOG).

## Milestones
| # | Goal | Status |
|---|---|---|
| M1 | Environment, Maven/JavaFX skeleton, git, docs, project skills | Done (see PROGRESS) |
| M2 | Grid model, map loader, Canvas rendering | Done |
| M3 | Player movement and collision (manual mode) | Done |
| M4 | BFS + DFS + tests | Done |
| M5 | Greedy + A* + heuristic tests | Done |
| M6 | Search visualization and playback controls (incl. optional in-game AI panel, see DESIGN_PROPOSAL §6–7) | Done |
| M7 | Food, energy, win/lose rules | Done (resource-aware planning declined by owner) |
| M8 | Comparison and metrics screen | Done |
| M9 | UI polish, assets, character selection | Done (approved by the owner 2026-12-05) |
| M10 | Regression, code review, final docs, demo guide | Done (see PROGRESS, final check); owner runs MANUAL_CHECKLIST before submitting |

## Visual direction gate
Final look = polished modern 2D survival game with the four team characters (see UI_UX_GUIDELINES). The current grid view is a prototype and is not rebuilt without an approved design proposal. Proposal due at the start of M6; polish and asset work in M9.

## Risks
JavaFX launch issues (mitigated: Launcher + javafx-maven-plugin, verified); animation performance on big maps (replay + speed cap); timing noise (warm-up, median); scope creep from resource-aware planning (needs approval).
