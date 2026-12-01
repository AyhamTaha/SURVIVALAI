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

## Pixel art and characters (Milestone 9)
`pixel/PixelSheet` (pure Java parser/renderer of text sprites), `character/` (`CharacterStyle`, `Characters`: palette-only differences on one shared hero shape), `render/Art` (JavaFX images from sheets). `GridRenderer.draw(..., Art, heroImage)` is the only place that draws sprites; passing null art keeps the flat prototype look. Facing and walk frame are view state kept in `ui/App` (the engine knows nothing about them). Game logic, search and rules are unchanged by the art; sprites and palettes are data files. Details: `docs/ASSET_SPEC.md`.

## Levels and metrics (Milestone 8)
`level/Level`, `Levels` (map resource + `GameRules`), `metrics/BenchmarkRunner` → `ComparisonReport` of `AlgorithmStats`, `metrics/BenchmarkCli`, `search/SearchAlgorithms`. All pure Java. `ui/ResultsWindow` only displays a report; `ui/App` owns the level selector and creates the report. Benchmarks run with recording off so timing is not distorted.

## Rules layer (Milestone 7)
`rules/GameRules` (numbers), `GameEngine` (state: player, moves, energy, eaten food, status; `tryMove`, `reset`, `copy`, `preview(path)`), `GameStatus` (PLAYING, WON, LOST), `PathPreview`. Pure Java and deterministic. The engine is the single source of truth for energy and food; the renderer receives `consumedFood()` as a read-only set and the UI never computes rules.

## Rendering independence (owner requirement)
The final visuals (sprites, animations, environments, modern HUD) will replace the prototype `GridRenderer`. To keep that cheap: `GameEngine`, `GameMap`, `SearchResult`/`SearchStep` and `SearchPlayback` expose plain data only (positions, tile types, events); renderers read them and never write back. Sprites, tile themes and animations will be data-driven resources. Planned: a small `GameRenderer` interface in `render/` so the prototype and the final renderer are interchangeable (introduced when the design is approved, not before).

## Search ↔ game communication
The game builds a `SearchProblem<Position>` from a `GameMap` (start, goal test, neighbors in order U,R,D,L, unit step cost). An algorithm returns a `SearchResult`: found flag, path, expansion order, nodes expanded, path length, elapsed time, and a recorded list of `SearchStep` events when recording is enabled.

## Visualization
Replay model: the search runs to completion (off the UI thread if needed), then `SearchPlayback` replays steps with a timer; explored / frontier / final path are drawn as overlays. Benchmark timing is measured with recording disabled.

## Energy/food
MVP: search plans on position only; `GameEngine` applies energy drain and food pickup while the character follows the path. Resource-aware planning would extend the state to (position, energy, collected food) — requires owner approval.

Playback (Milestone 6): `playback/SearchPlayback` is pure Java (replay over recorded `SearchStep`s, one expansion per step, `PlaybackSnapshot` read-only view); `ui/AiPanel` drives it with an `AnimationTimer`; `render/GridRenderer` draws the snapshot as an overlay. A future sprite renderer only needs to consume `PlaybackSnapshot`.

Status (after Milestone 6, adds `playback`, `ui/AiPanel`, `Direction.between`; the rest as after Milestone 5): implemented `model` (Position, Direction, TileType, GameMap), `map` (MapLoader, MapFormatException), `rules` (GameEngine, MoveResult, GameStatus), `heuristic` (Heuristic, ManhattanHeuristic), `search` (SearchProblem, SearchAlgorithm, SearchResult, SearchStep, GridSearchProblem, BreadthFirstSearch, DepthFirstSearch, GreedyBestFirstSearch, AStarSearch), `render` (ColorTheme, GridRenderer), `ui` (App, Launcher). `metrics`, `playback` are not started. The search layer is not connected to the UI yet.
