# Architecture (after the adventure upgrade, 2026-12-03)

Package root `com.surviveai`. Dependency direction: `ui` → `render`/`playback` → `rules`/`search`/`metrics`/`level`/`visual` → `model`/`map`/`heuristic`.
**Rule (checked by searching every `import javafx`):** only `ui/` and `render/` import JavaFX. `search`, `model`, `map`, `rules`, `heuristic`, `metrics`, `level`, `playback`, `visual`, `character` and `pixel` are pure Java and unit-tested without a window (`visual` and `character` may read images and files with the JDK).

| Package | Responsibility |
|---|---|
| `model` | `Position`, `Direction`, `TileType`, `GameMap` |
| `map` | `MapLoader` (text maps: `#` wall, `.` floor, `S` start, `E` exit, `F` food) |
| `search` | `SearchProblem<S>`, `SearchAlgorithm`, `SearchResult`, `SearchStep`, `GridSearchProblem`, `BreadthFirstSearch`, `DepthFirstSearch`, `GreedyBestFirstSearch`, `AStarSearch`, `SearchAlgorithms.all()` |
| `heuristic` | `Heuristic`, `ManhattanHeuristic` |
| `rules` | `GameEngine` (single source of truth for energy, food, moves, win/lose), `GameRules`, `GameStatus`, `MoveResult`, `PathPreview`, `Stars`, `LossReason`; the monster: `EnemyController`, `EnemySpawn`, `SafePlanner` |
| `playback` | `SearchPlayback` + `PlaybackSnapshot` (step / run / pause / reset over recorded `SearchStep`s), `SearchNarrator` (explains each step), `AgentController` (search, ready, walk; whether move keys steer), `WalkSpeed`, `WalkRemark` (what the walker says when it replans), `SearchTrace` (trace table of a recorded search) |
| `metrics` | `BenchmarkRunner`, `ComparisonReport`, `AlgorithmStats`, `BenchmarkCli`, `TraceCli` (console traces and special test cases) |
| `level` | `Level`/`Levels` (text maps + rules), `PlayableLevel`/`PlayableLevels` (adds the terrain look; level 4 = generated island) |
| `visual` | Pure-Java pixel work: pack loading (`PackFile`, `PackAssets`), terrain (`PackGround`, `Autotile`, `PackObjects`), heroes (`HeroLook`, `PortraitPainter`, `CharacterPainter`, `Brush`), `IslandGenerator`, `TerrainMap`, `Camera`, `MoveAnimator`, `Footprint`, `Mood`, `Weather` |
| `character` | `CharacterSpec`/`CharacterSpecs` (generic hair/beard/outfit styles; per-person files are local), legacy `CharacterStyle`/`Characters` |
| `render` | JavaFX drawing only: `IslandRenderer`, `Effects`, `EnemySprites`, `RobotSprites`, `PackText`, `ColorTheme`, `MiniMap`, `SpriteImages`; legacy `GridRenderer`, `Art` |
| `ui` | `Launcher`, `App` (menu, survivor select, game), `Session`, `MainMenuView`, `CharacterSelectView`, `GameView`, `AiDrawer` + `AiPanel`, `ResultsWindow`, `Sounds`, `HowToPlay` |

## Key design decisions
- **Logic never knows about looks.** The logic grid (`GameMap`) is the truth; `TerrainMap` (ground, biome, decorations) is derived/generated from it. Obstacles and water are `WALL`; berry bushes are `FOOD`. Changing art cannot change a search result.
- **Search ↔ game.** `GridSearchProblem` adapts a `GameMap` (neighbors Up, Right, Down, Left; unit cost). An algorithm returns a `SearchResult` (found, path, expansion order, counts, time, optional recorded steps). The same problem object is given to all four algorithms.
- **Visualization by replay.** The search runs to completion, then `SearchPlayback` replays one expansion per step; the panel draws explored / frontier / path as overlays. Benchmarks run with recording off.
- **Energy and food.** Planning is on position only; `GameEngine` applies energy and food while the hero walks the path, and `preview(path)` predicts the outcome. Resource-aware planning was declined by the owner (see `docs/AI_ALGORITHMS.md` for the state-space explanation).
- **Personal data stays local.** Photos live in `assets/team-originals/`; per-person `.character` files in `src/main/resources/sprites/characters/`; both git-ignored. Code holds only generic styles and a built-in "Explorer" so the game runs without them.

- **The monster changes no search code.** `SafePlanner` gives the same algorithms a problem with the monster's cell and neighbours removed, and falls back to the plain problem when no route is left.
- **Effects and sound are decoration.** They read the state and never change it; a missing sound file or audio device means silence.

## Legacy code kept on purpose
`pixel/PixelSheet`, `render/GridRenderer`, `Art`, `character/CharacterStyle`, `Characters`, `visual/GroundLayer` (only its tile size is still used) and the `.pix` sheets come from earlier prototypes. They remain, with their tests, and can be deleted later.
