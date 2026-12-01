# Project Plan

**MVP:** start menu, grid map with walls/start/exit/food, manual movement, AI mode with BFS/DFS/Greedy/A*, search visualization (explored + path), run/pause/step/reset, energy, results/comparison screen.

**Mandatory vs optional:** algorithms, visualization, metrics, tests = mandatory. Map generator, explain panel, hazards, human-vs-AI, sound = optional (see IMPROVEMENT_BACKLOG).

## Milestones
| # | Goal | Status |
|---|---|---|
| M1 | Environment, Maven/JavaFX skeleton, git, docs, project skills | Done (see PROGRESS) |
| M2 | Grid model, map loader, Canvas rendering | Pending |
| M3 | Player movement and collision (manual mode) | Pending |
| M4 | BFS + DFS + tests | Pending |
| M5 | Greedy + A* + heuristic tests | Pending |
| M6 | Search visualization and playback controls | Pending |
| M7 | Food, energy, win/lose rules | Pending |
| M8 | Comparison and metrics screen | Pending |
| M9 | UI polish, assets, character selection | Pending |
| M10 | Regression, code review, final docs, demo guide | Pending |

## Risks
JavaFX launch issues (mitigated: Launcher + javafx-maven-plugin, verified); animation performance on big maps (replay + speed cap); timing noise (warm-up, median); scope creep from resource-aware planning (needs approval).
