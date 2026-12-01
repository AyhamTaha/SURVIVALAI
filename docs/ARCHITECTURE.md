# Architecture

Package root: `com.surviveai`. Dependency direction: `ui/render/playback` → `rules/search/metrics` → `model/map/heuristic`. Nothing in the lower layers imports JavaFX.

| Package | Responsibility |
|---|---|
| `model` | `Position`, `Direction`, `TileType`, `GameMap`, `GameState`, `Player` (immutable where possible) |
| `map` | `MapLoader` (text maps: `#` wall, `.` floor, `S` start, `E` exit, `F` food), `MapValidator`, built-in levels |
| `search` | `SearchProblem<S>`, `SearchAlgorithm`, `SearchResult`, `SearchStep`, `BfsSearch`, `DfsSearch`, `GreedySearch`, `AStarSearch` |
| `heuristic` | `Heuristic`, `ManhattanHeuristic` |
| `rules` | `GameEngine`, movement/energy rules — deterministic |
| `metrics` | `SearchMetrics`, `BenchmarkRunner`, `ComparisonReport` |
| `playback` | `SearchPlayback`: run/pause/step/reset over recorded `SearchStep`s |
| `render` | Canvas `GridRenderer`, sprites, color theme |
| `ui` | `Launcher`, `App`, views, controllers |

## Search ↔ game communication
The game builds a `SearchProblem<Position>` from a `GameMap` (start, goal test, neighbors in order U,R,D,L, unit step cost). An algorithm returns a `SearchResult`: found flag, path, expansion order, nodes expanded, path length, elapsed time, and a recorded list of `SearchStep` events when recording is enabled.

## Visualization
Replay model: the search runs to completion (off the UI thread if needed), then `SearchPlayback` replays steps with a timer; explored / frontier / final path are drawn as overlays. Benchmark timing is measured with recording disabled.

## Energy/food
MVP: search plans on position only; `GameEngine` applies energy drain and food pickup while the character follows the path. Resource-aware planning would extend the state to (position, energy, collected food) — requires owner approval.

Status (after Milestone 3): implemented `model` (Position, Direction, TileType, GameMap), `map` (MapLoader, MapFormatException), `rules` (GameEngine, MoveResult, GameStatus), `render` (ColorTheme, GridRenderer), `ui` (App, Launcher). `search`, `heuristic`, `metrics`, `playback` are not started.
