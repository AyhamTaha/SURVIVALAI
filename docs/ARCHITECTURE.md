# Architecture (final, after Milestone 10)

Package root `com.surviveai`. Dependency direction: `ui` → `render`/`playback` → `rules`/`search`/`metrics`/`level`/`visual` → `model`/`map`/`heuristic`.
**Rule (checked in M10 by searching every `import javafx`):** only `ui/` and `render/` import JavaFX. `search`, `model`, `map`, `rules`, `heuristic`, `metrics`, `level`, `playback`, `visual`, `character` and `pixel` are pure Java and unit-tested without a window.

| Package | Responsibility |
|---|---|
| `model` | `Position`, `Direction`, `TileType`, `GameMap` |
| `map` | `MapLoader` (text maps: `#` wall, `.` floor, `S` start, `E` exit, `F` food) |
| `search` | `SearchProblem<S>`, `SearchAlgorithm`, `SearchResult`, `SearchStep`, `GridSearchProblem`, `BreadthFirstSearch`, `DepthFirstSearch`, `GreedyBestFirstSearch`, `AStarSearch`, `SearchAlgorithms.all()` |
| `heuristic` | `Heuristic`, `ManhattanHeuristic` |
| `rules` | `GameEngine` (single source of truth for energy, food, moves, win/lose), `GameRules`, `GameStatus`, `MoveResult`, `PathPreview` |
| `playback` | `SearchPlayback` + `PlaybackSnapshot`: step / run / pause / reset over recorded `SearchStep`s |
| `metrics` | `BenchmarkRunner`, `ComparisonReport`, `AlgorithmStats`, `BenchmarkCli` |
| `level` | `Level`/`Levels` (text maps + rules), `PlayableLevel`/`PlayableLevels` (adds the terrain look; level 4 = generated island) |
| `visual` | Pure-Java pixel painting: `PixelCanvas`, `Noise`, `GroundPainter`, `Decor`, `ObjectSprites`, `IslandGenerator`, `TerrainMap`, `CharacterPainter`, `Camera`, `MoveAnimator`, `Footprint`, `Mood` |
| `character` | `CharacterSpec`/`CharacterSpecs` (generic hair/beard/outfit styles; per-person files are local), legacy `CharacterStyle`/`Characters` |
| `render` | JavaFX drawing only: `IslandRenderer` (ground image, water animation, y-sorted sprites, ambient effects, lighting), `MiniMap`, `SpriteImages`; legacy `GridRenderer`, `Art`, `ColorTheme` |
| `ui` | `Launcher`, `App` (navigator: menu → survivor select → game), `Session`, `MainMenuView`, `CharacterSelectView`, `GameView`, `AiDrawer` + `AiPanel`, `ResultsWindow` |

## Key design decisions
- **Logic never knows about looks.** The logic grid (`GameMap`) is the truth; `TerrainMap` (ground, biome, decorations) is derived/generated from it. Obstacles and water are `WALL`; berry bushes are `FOOD`. Changing art cannot change a search result.
- **Search ↔ game.** `GridSearchProblem` adapts a `GameMap` (neighbors Up, Right, Down, Left; unit cost). An algorithm returns a `SearchResult` (found, path, expansion order, counts, time, optional recorded steps). The same problem object is given to all four algorithms.
- **Visualization by replay.** The search runs to completion, then `SearchPlayback` replays one expansion per step; the panel draws explored / frontier / path as overlays. Benchmarks run with recording off.
- **Energy and food.** Planning is on position only; `GameEngine` applies energy and food while the hero walks the path, and `preview(path)` predicts the outcome. Resource-aware planning was declined by the owner (see `docs/AI_ALGORITHMS.md` for the state-space explanation).
- **Personal data stays local.** Photos live in `assets/team-originals/`; per-person `.character` files in `src/main/resources/sprites/characters/`; both git-ignored. Code holds only generic styles and a built-in "Explorer" so the game runs without them.

## Legacy code kept on purpose
`pixel/PixelSheet`, `render/GridRenderer`, `Art`, `ColorTheme`, `character/CharacterStyle`, `Characters` and the `.pix` sheets are the Milestone-9 prototype. The current game does not use `GridRenderer`; they remain (with their tests) because removing them would drop tested, working code for no functional gain. Safe to delete later.
