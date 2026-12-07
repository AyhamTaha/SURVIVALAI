# Progress

## Milestone 1 — Environment and skeleton (2026-12-01) — complete
Done and verified:
- JDK 21.0.13 installed (`javac 21.0.13.1`).
- Maven Wrapper 3.9.9 working (`mvnw -v`).
- `pom.xml` (Java 21, JavaFX 21.0.5, JUnit 5.10.3); `.\mvnw.cmd test` → BUILD SUCCESS, 1 test, 0 failures.
- `javafx:run` opened a window titled "SURVIVE: AI" (confirmed by process window title; not visually screenshotted).
- Local git repo initialised; docs, CLAUDE.md, README, 3 project skills created.

Limitations: no gameplay or algorithms yet; no remote repository; no plugins installed (none suitable).

## Milestone 2 — Grid model, map loader, rendering (2026-12-01) — complete
Done and verified:
- `model`: `Position` (record, `move`, `manhattanTo`), `Direction` (order UP, RIGHT, DOWN, LEFT), `TileType`, immutable `GameMap` (bounds, walkability, `neighbors()` in fixed order, validation, defensive copy).
- `map`: `MapLoader.parse/loadResource` (legend `# . F S E`) with `MapFormatException` for empty, ragged, unknown-character, missing/duplicate start or exit.
- `render`: `ColorTheme`, `GridRenderer` (tile size fits the window, redraws on resize). `ui/App` shows `maps/level1.txt` (20x13).
- Tests: 13 total (7 `MapLoaderTest`, 5 `GameMapTest`, 1 smoke) — all pass in `.\mvnw.cmd -q test`. Includes a test-only flood fill proving level1's exit is reachable.
- Launched the app and captured the window: walls, floor, start (blue circle) and food (red) render. The capture was cropped by screen scaling, so the exit marker was not seen on screen.

Limitations: no player, input, search or HUD yet; only one level; renderer is not unit-tested (visual check only).

## Milestone 3 — Player movement and collision (2026-12-01) — complete
Done and verified:
- `rules/GameEngine`: deterministic engine for one run — `tryMove(Direction)` returns `MOVED`, `BLOCKED` (wall or map edge, not counted) or `GAME_OVER`; move counter; `WON` when the exit is reached; `reset()`. `MoveResult`, `GameStatus` enums. No JavaFX.
- `render/GridRenderer` draws the player (teal) and the start cell as a ring; `ui/App` handles arrows/WASD and R, with a status bar (moves, win message). The UI only forwards input and redraws.
- Tests: 21 total, all pass (`GameEngineTest`: 8 new — start state, moves, wall block, map edge, win, ignored moves after win, reset, detour path, null map).
- Manual check: launched the app, sent real key presses (S, S, D) and captured the window: player moved two cells, status showed "Moves: 2", blocked D was not counted, exit marker visible.

Limitations: the win-message screen and reset key were covered by unit tests but not by a screenshot; no food/energy yet (Milestone 7); the engine will be driven by search paths in AI mode later.

## Milestone 4 — BFS and DFS (2026-12-01) — complete
Done and verified:
- `search/`: `SearchProblem<S>`, `SearchAlgorithm`, `SearchResult` (+ `SearchStep`, package-private `SearchNode`, `StepLog`), `GridSearchProblem`, `BreadthFirstSearch` (FIFO queue + discovered set), `DepthFirstSearch` (explicit stack + closed set, neighbors pushed in reverse to keep U,R,D,L order). No JavaFX.
- Tests: 56 total, all pass (`.\mvnw.cmd -q test`). New: 26 contract tests (13 properties x BFS and DFS: valid path, unreachable goal, blocked start, blocked goal, out-of-bounds, start == goal, boundaries, step recording on/off, determinism, explored order/no duplicates, 300x300 map without stack overflow, level 1), 6 BFS tests, 3 DFS tests. Hand-traced expansion orders for BFS and DFS match the code exactly.
- Real run on level 1: BFS path 40 / 94 expanded; DFS path 40 / 46 expanded (level 1 is almost a perfect maze, so DFS is not longer here).

Limitations: no timing benchmark yet; no heuristic-based algorithms yet; steps are recorded but not visualized (Milestone 6); level 1 does not demonstrate DFS non-optimality (backlog #9).

## Owner clarification on visuals (2026-12-01)
Recorded in `docs/UI_UX_GUIDELINES.md`, `docs/PROJECT_PLAN.md`, `docs/ARCHITECTURE.md` and `CLAUDE.md`: final game must be a polished modern 2D survival game using the four team characters; current grid view is a prototype and unchanged; logic/rendering stay separated; **design proposal + owner approval required before major visual changes** (proposal due at the start of Milestone 6).

## Milestone 5 — Heuristic, Greedy Best-First, A* (2026-12-01) — complete
Done and verified:
- `heuristic/`: `Heuristic`, `ManhattanHeuristic`. `SearchProblem.heuristic()` hook (default 0). `GreedyBestFirstSearch`, `AStarSearch`, `QueueEntry`.
- Tests: 92 total, all pass (`.\mvnw.cmd test`, BUILD SUCCESS). New: heuristic admissible/consistent (3), Greedy/A* specifics incl. hand-traced expansion (5), seeded 400-map cross-check of all four algorithms (1), and the shared contract test now runs for all four algorithms (52 cases).
- Cross-check result: A* = BFS length on all 220 solvable random maps; DFS non-optimal on 190, Greedy on 92 (real run output).
- Level 1 single run: BFS 40/94, DFS 40/46, Greedy 40/68, A* 40/86 (path/expanded).

Limitations: no timing benchmark yet (Milestone 8); algorithms not yet connected to UI; level 1 does not separate the algorithms (backlog #9); inconsistent heuristics are not exercised beyond the zero heuristic.

## Design proposal (2026-12-01)
`docs/DESIGN_PROPOSAL.md` written and presented with an interactive mockup. Owner approved: art direction A (top-down pixel art, survival island), stylised pixel heroes, character sprites kept out of git. AI visualization panel requirement recorded (backlog #10).

## Milestone 6 — Search visualization and AI panel (2026-12-01) — complete
Done and verified:
- `playback/SearchPlayback` (pure Java): replays a recorded search one expansion at a time — `step`, `stepBack`, `reset`, `seek`, read-only `PlaybackSnapshot` (explored, frontier, current, final path, counts). `Direction.between(a, b)` added.
- `render/GridRenderer`: overlay for explored (amber tint), frontier (cyan dots), final path (white line with dark outline), current cell (magenta ring); `ColorTheme` constants. Prototype look otherwise unchanged.
- `ui/AiPanel` + `ui/App`: optional panel (Tab or the toggle button) with algorithm selector, plain-language description, "shortest path guaranteed: yes/no", Run/Pause, Back, Step, Reset, speed slider (1-60 cells/s), live metrics (cells expanded k/total, frontier size, path length, search time), status line, legend, and **Walk path** (character follows the found path through `GameEngine`). Plans from the player's current cell; moving or resetting invalidates the plan. Styling in `resources/css/game.css`.
- No change to `search/`, `rules/`, `map/`, `model/` apart from `Direction.between`.
- Tests: 107 total, all pass (`.\mvnw.cmd test`, BUILD SUCCESS). New: 13 playback tests (hand-trace, step back, seek, reset, not-found, blocked start, recorded steps required, replay agrees with result for all four algorithms), 2 direction tests.
- Manual check in the running game with real mouse input and screenshots: BFS mid-run (39 / 94 cells, frontier 3, current ring) and finished (94 / 94, path 40 moves); A* finished (86 / 86, 40 moves); DFS finished (46 / 46, 40 moves, "shortest guaranteed: no"); Walk path moved the character along the path (Moves: 32 at capture). Numbers equal the headless runs from Milestone 5.

Limitations: search time shown is the best of 5 unrecorded runs (indicative; rigorous benchmark in Milestone 8); the frontier is shown as a set (a cell queued twice shows once); Back/Walk-path-complete/Tab-hide were not separately screenshotted (Back is covered by unit tests); level 1 is a corridor maze so algorithms look alike (backlog #9); the window must stay un-minimized for the walk animation to progress.

## Milestone 7 — Food, energy, win/lose (2026-12-01) — complete
Done and verified:
- `rules/GameRules` (max 40, start 30, move cost 1, food +10; validated), `GameStatus.LOST`, `GameEngine`: energy per move, food eaten once (capped), win/lose ordering (exit wins even at 0 energy; food on the same move can save), `consumedFood()`, `copy()`, and `preview(path)` which predicts a path's outcome on a copy without touching the game (`PathPreview`).
- UI: energy bar in the top bar (green / amber / red) with number and food-eaten counter; eaten food disappears from the map; win and lose messages; AI panel "Energy check" row (survives / runs out after k moves) for the found path.
- Tests: 120 total, all pass (`.\mvnw.cmd test`, BUILD SUCCESS). New: 13 in `EnergyRulesTest` (rules validation, cost, blocked moves free, food once and cap, lose, win at 0, food saves, reset, copy, preview, and level 1 boundaries: start 30 wins with 0 left after 40 moves, start 29 loses at move 39).
- Manual check in the running game (mouse + keyboard + screenshots): A* run showed "Energy check: survives, 0 left at exit"; Walk path reached the exit in 40 moves with 0 energy and 1 food eaten (HUD 0 / 40, win message); after R and 30 wasted moves the HUD showed 0 / 40 and "Out of energy after 30 moves".
- State-space implications of resource-aware planning explained in `docs/AI_ALGORITHMS.md` (110 / 4,510 / 72,160 states on level 1). **Not implemented** — owner declined on 2026-12-01 (backlog #8).

Limitations: search still ignores energy (plans minimum moves); only level 1; food values not yet configurable from the UI; the "wasted moves" loss was tested by keyboard, not for every edge case in the UI (edge cases are unit-tested).

## Milestone 8 — Algorithm comparison and metrics (2026-12-01) — complete
Done and verified:
- `metrics/`: `BenchmarkRunner` (warm-up runs discarded, median of measured runs, recording off), `AlgorithmStats`, `ComparisonReport` (extra moves vs shortest, text table), `BenchmarkCli` (all levels from the command line). `search/SearchAlgorithms.all()` gives the four algorithms in fixed order.
- `level/`: `Level` (map + energy rules) and `Levels` (3 levels). New open maps `level2.txt` (22x12, seed 26) and `level3.txt` (30x16, seed 16) — backlog #9 done. Energy rules per level calibrated so the shortest path survives and DFS's long path does not (tests).
- UI: level selector in the top bar; AI panel button **Compare all algorithms** opens the results window (`ui/ResultsWindow`): table (path found, path length, extra moves, cells expanded, median time, shortest guaranteed, energy check per algorithm) + bar charts of cells expanded and path length + the timing method note.
- Tests: 129 total, all pass (`.\mvnw.cmd test`, BUILD SUCCESS). New: 6 `BenchmarkRunnerTest` (median, validation, counts equal direct searches, extra moves, unreachable goal, table text), 3 `LevelsTest`.
- Real benchmark output recorded in `docs/AI_ALGORITHMS.md`. Verified in the running game with screenshots: Level 3 selected, A* run (235 / 235 cells, 40 moves, survives with 16 left), results window opened with the table and charts (BFS 325 cells, DFS 114 moves and runs out after 76, Greedy 48 moves, A* 235 cells; numbers equal the CLI counts).

Limitations: timings are microseconds and noisy (documented, not hidden); the benchmark runs on the UI thread (fast on these maps, would need a background task on very large maps); levels 2 and 3 are generated test-bed maps, not final art; level 1-3 are the only levels; the results window has no export button.

## Visual concepts v3 (2026-12-01) — delivered, awaiting owner approval
Owner approved the pixel-art direction but asked for higher quality: refined characters (Ayham redesigned, Mustafa's beard almost invisible, Luay and Rawad kept, more natural proportions), a richer varied island, and the AI panel on the side, collapsible. Delivered concept pages (`concepts/`, git-ignored) and `docs/VISUAL_CONCEPTS.md` (feedback table, implementation review, recommended plan, decisions). The concept's search playback mirrors the Java algorithms and energy rules. **No game code changed**; the 145 tests are unchanged. Full art implementation is blocked on the owner's approval.

## Owner feedback on Milestone 9 part 1 (2026-12-01) — slice rejected as too simple; concept phase
The owner wants a much richer, immersive pixel-art survival look and four individually recognisable characters. Production art is **paused**; concept pages were produced instead (`docs/VISUAL_CONCEPTS.md`: environment with HUD and AI drawer, four characters, menu / character select / results). Nothing from the concepts is implemented in the game; implementation waits for owner approval. Existing logic, algorithms and the 145 tests are unchanged.

## Milestone 9, part 1 — pixel-art vertical slice (2026-12-01) — built, then rejected by the owner as too basic (kept in the repo as the working baseline)
Per the approved proposal the slice comes first, so the look can be reviewed before the rest is built.
Done and verified:
- `docs/ASSET_SPEC.md`: text pixel-art format, sizes (16x16), files, rules, what is committed vs git-ignored.
- `pixel/PixelSheet` (pure Java): parses `.pix` sheets (palette, sprites, `mirror`, `extends` + `row N:` overrides, color overrides, `flipX`), strict validation with `PixelFormatException`.
- Original art in `resources/sprites/`: `tiles.pix` (3 grass variants with flowers, tree, rock, berry bush, golden exit flag), `hero.pix` (generic hero: front/back/side x 2 walk frames; left = mirrored side).
- `character/`: `CharacterStyle`, `Characters` (neutral Explorer always present; team palettes from git-ignored `sprites/characters/<id>.properties`). Only **Ayham** exists so far.
- `render/Art` (loads sheets, deterministic tile variants, cached images), `GridRenderer` draws sprites (crisp, smoothing off) when art is available and falls back to the flat prototype look otherwise. `ui/App`: character selector + portrait in the top bar, hero faces the last move and alternates walk frames per move.
- Tests: 145 total, all pass (`.\mvnw.cmd test`, BUILD SUCCESS). New: 8 `PixelSheetTest`, 4 `SpriteSheetsTest` (every shipped sprite is 16x16, symbols defined, ground tiles opaque, front symmetric), 4 `CharactersTest`.
- Manual check in the running game with real key presses and zoomed screenshots: pixel tiles, berry bushes, flag, hero front/back/side right/left and both walk frames, character selector and portrait; AI overlay, energy bar and panel unchanged on top of the new art. One refinement made after the first look (face proportions).
- Privacy: palette files and screenshots showing the sprite are git-ignored; verified no such file is tracked.

Limitations / not done yet: only Ayham has a palette (Mustafa, Luay, Rawad pending your OK of the style; Luay's wavy and Rawad's curly hair need hair-shape variants beyond a recolor); no arms or idle animation; no main menu / character-select screen yet (the selector is a dropdown); results window and AI panel keep the dark UI style; levels 2 and 3 are still random test-bed maps drawn with the same tiles; walls are trees/rocks only (no water).

Next (after review): remaining three characters, hair variants, main menu + character-select screen, results screen polish, idle animation; then Milestone 10 (regression, code review, final docs, demo guide).

## Milestone 9, full implementation of the approved v3 design (2026-12-01)
Owner approved the v3 concepts (with a final Ayham refinement) and asked for the full implementation while keeping logic, algorithms and tests intact.
Done and verified:
- Visual core (`visual/`, pure Java, no JavaFX): pixel canvas, deterministic noise, ground painter (dithered biome borders, wet sand, animated water with foam), decor (fallen logs, flowers, mushrooms, reeds, swaying grass), object sprites (trees with sway, rocks, bushes, tent, campfire frames, dock, boat), island generator (30x18, solvability checked), camera (follow/pan/clamp/margin), move animator, footprints, day/golden/night mood, character painter (4 directions, idle + 4-frame walk, hair/beard/outfit styles).
- Characters: Ayham refined (beard confined to lower face/jaw below the eyes, narrower face, textured forward hair, same clothing). Luay, Mustafa, Rawad unchanged in design. Per-person specs live in git-ignored `src/main/resources/sprites/characters/<id>.character`; code contains only generic styles; the built-in "Explorer" always works.
- UI: main menu, survivor-selection screen (turntable, outfit buttons), game screen with HUD card (portrait, energy segments, food, moves), minimap, collapsible AI drawer (Tab) wrapping the existing AiPanel, results card (win/lose, play again, compare, next level, menu). Levels 1-3 get the island look via `TerrainMap.derive`; level 4 is the generated island. Logic/search/rules untouched.
- Tests: 174 total, all pass (`.\mvnw.cmd -B test`, BUILD SUCCESS) — the original 145 plus new visual, level and camera tests.
- Checked in the real running game by screenshots: menu, survivor select, island camp, AI run (A*), walk-path to the boat, results card, collapsed drawer, light moods.

Limitations: side-view faces are small (~32x55 px sprite) so likeness is limited; the results card covers the hero at the boat; legacy `pixel/`, `Art`, `GridRenderer`, `Characters` remain as unused fallback; no bundled pixel font; sprites/photos are local only and the push to GitHub still needs the owner's credentials.

## Milestone 10 — regression, review, final docs (2026-12-01)
Done and verified:
- Clean build + full suite: `.\mvnw.cmd -B clean test` → BUILD SUCCESS, 174 tests, 0 failures/errors (summed from surefire reports). `BenchmarkCli` re-run: path lengths and cell counts equal the table in `docs/AI_ALGORITHMS.md` (BFS/A* 94/86, 149/105, 325/235); times differ run to run, as documented.
- Architecture audit: searched every `import javafx` — only `ui/` and `render/` use it. `search`, `model`, `map`, `rules`, `heuristic`, `metrics`, `level`, `playback`, `visual`, `character`, `pixel` are JavaFX-free. No TODO/FIXME; the only `System.out` is in the CLI benchmark.
- Review finding: `render/GridRenderer`, `Art`, `ColorTheme`, `pixel/`, `CharacterStyle`/`Characters` are unused by the current game (prototype fallback). Kept, with tests, and documented as removable in `docs/ARCHITECTURE.md`.
- Docs: `ARCHITECTURE.md` rewritten to match the code; `TESTING_STRATEGY.md` count/scope; `IMPROVEMENT_BACKLOG.md` statuses corrected; README and CLAUDE.md updated; new `DEMO_GUIDE.md` and `PROFESSOR_QA.md`.
- Privacy check: no photos, `.character` files, concepts or screenshots tracked in git.

Not done / limitations: no automated UI tests (manual screenshots only); push to GitHub needs the owner's credentials; the Compare window, DFS/Greedy visualisation and Ayham's likeness against the photo were not re-reviewed after the v3 UI; unused prototype classes remain.

## Final visual pass (2026-12-01)
Checked in the running game: Level 3 with DFS (129 / 129 cells, 114 moves, "runs out after 76 moves", final path drawn), Compare window (BFS 325 cells / DFS 129 / Greedy 55 / A* 235; paths 40 / 114 / 48 / 40; energy results match the benchmark table), menu, collapsed/open AI drawer, Ayham's four-direction sprite against his reference photo (short dark textured hair, brown eyes, full beard around mouth and jaw, beige shirt; likeness is stylised, limited by sprite size). Fix: Compare table no longer shows a stray empty row. Tree crowns covering the hero: fixed (trees in front fade to 42% while overlapping him). Side-view faces remain small. Suite re-run: BUILD SUCCESS.

## Final audit (2026-12-01)
Full suite: 174 run, 0 failures, 0 errors, 0 skipped (BUILD SUCCESS). In the running game: BFS L1 (94 cells, 40 moves, survives 0 left); A* L1 (86 / 40); A* L2 (105 / 28, survives 4 left); DFS L3 (129 / 114, runs out after 76); Greedy L4 (21 / 20 moves); A* L4 (27 / 20 moves) then Walk path to the boat -> win card (energy 26 -> 6); Compare window (all four on L3); Step / Back; manual WASD/arrows movement with energy drain; food pickup (+10, capped at max); out-of-energy card; tree fade. Bug fixed: movement keys could stay "held" if the key release was swallowed by a focused control or lost on focus change (hero kept walking); release is now handled by a scene event filter and cleared on focus loss. Not verified individually in the panel: BFS/DFS/Greedy on L2, DFS/Greedy on L1, BFS/Greedy/A* on L3 and BFS/DFS on L4 (the compare window and CLI benchmark cover the L3 counts; the others rely on the same tested search classes).

## Adventure upgrade — AI Agent and hero assist (2026-12-03)
Menu: PLAY (your hero; 1-4 search, ENTER walks, H hint) and AI AGENT (robot searches, then walks itself), with a
narrated speech bubble and log. Also fixed: NEXT LEVEL on the results card did not load the next level.

Checked with an off-screen JavaFX harness (real views, simulated time and key events; not a human at the keyboard).
AI Agent, every level and algorithm (result of walking the found path with the level's energy rules):

| Level | BFS | DFS | Greedy | A* |
|---|---|---|---|---|
| 1 | 40 moves, won | 40, won | 40, won | 40, won |
| 2 | 28, won | 62-move path, out of energy after 32 | 30, won | 28, won |
| 3 | 40, won | 114-move path, out of energy after 76 | 48, won | 40, won |
| 4 | 20, won | 64-move path, out of energy after 36 | 20, won | 20, won |

Play mode: H marks the next cell for 2.5 s; a finished search waits for ENTER; a move key, R or a level change stops
the walk; algorithm, hint and ENTER keys do nothing after the game is over.

## Adventure upgrade — the red monster (2026-12-03)
Turn-based monster (moves every second move, A* towards the walker, a touch costs 15 energy and stuns it for 3 turns).
Automatic walks replan after it moves, first keeping out of its cell and the 4 cells around it, otherwise saying
"No safe route. Taking the risk." Top bar toggle `ENEMY: ON/OFF` (default on for Level 4, unavailable on Level 1).
The numbered search preview and Compare ignore the monster; the panel says so. This is repeated search on a changing
map: it does not predict the monster and is not optimal against it.

Off-screen harness (simulated time, not a human at the keyboard), AI Agent with the monster on:

| Level | BFS | DFS | Greedy | A* |
|---|---|---|---|---|
| 2 | lost after 17 moves | lost after 17 | lost after 17 | lost after 17 |
| 3 | won, 54 moves | lost after 46 | won, 50 | won, 48 |
| 4 | lost after 26 | lost after 36 | won, 30 | won, 30 |

An exhaustive search over all move sequences (throwaway tool) found a winning route on Levels 2, 3 and 4
(32, 40 and 22 moves), so Level 2 with the monster is winnable by hand but very tight: it is off by default there.

## Adventure upgrade — effects and weather (2026-12-03)
Footstep dust, sparkles on food and a star flash when it is eaten, flickering campfire light with sparks, fog on Level 2,
rain on Level 3, a glowing path with a running spark, a red glow around the monster at night. The frontier, path and
current cell are now drawn above light and weather. Drawing only. Checked in off-screen pictures (fog, rain, night,
night + rain): path and frontier stay readable. Not checked: smoothness on screen during real play.

## Adventure upgrade — sound (2026-12-03)
Footstep, food, search, hit, win, lose and click effects; looping waves, or rain on Level 3; `N` mutes. Adds the
official `org.openjfx:javafx-media` dependency; nine WAV files from the CC0 pack. A missing file or audio device means
silence. Checked: all nine files load and start in the JavaFX media engine (at volume zero). Not checked: how it
actually sounds — that needs the owner's ears. The pack's music is OGG, which JavaFX cannot play, so there is no music.

## Adventure upgrade — cleanup, docs, final check (2026-12-03)
Removed the unused old painters (`GroundPainter`, `ObjectSprites`, `Decor`, `DecorItem`) and their tests. Fixed two
things found in the final check: square notches around ponds and highland, and the Compare window opened from a result
card comparing the exit with itself. Updated README and docs. `.\mvnw.cmd -B clean test`: 230 tests, 0 failures.

Play-through with the off-screen harness (simulated keys and time, sound muted):
- AI Agent, all 4 levels x 4 algorithms: every run reached a result card. Levels 1-3 (no monster): all win except DFS
  on 2 and 3. Level 4 (monster): Greedy and A* win, BFS and DFS lose.
- Manual keys along a shortest route: win on 1-3; on level 4 walking straight into the monster loses.
- Compare window on level 3 (BFS 325 / DFS 129 / Greedy 55 / A* 235 cells; 40 / 114 / 48 / 40 moves), win and lose
  cards, menu, survivor select, and a run without the local character files (only Explorer, no errors).

Not checked: play by a person at a real window (smoothness, feel, keyboard focus), how it sounds, other screen sizes.

## Adventure upgrade — fix after the independent review (2026-12-04)
The speech bubble could show wrong numbers for Greedy (g and the rebuilt path) when searching from some cells: Greedy
takes the oldest of its duplicate frontier entries, the narrator assumed the newest. Fixed, with a test that runs all
four algorithms from every cell of every level and on seeded random maps. `.\mvnw.cmd -B clean test`: 231 tests,
0 failures.

## Menu, AI Agent control and silver robot (2026-12-05)
From the owner's play test. Fixed: in AI Agent mode a search started from the AI panel showed a route but the robot did not
walk it, and the arrow keys drove the robot. Now every way of starting a search ends in the robot walking, move keys
do not steer it, and four algorithm buttons sit on screen. New: main menu with two mode cards and an introduction,
How To Play, pause menu on Esc / MENU, robot speed, a reason on the loss card, steel-silver robot.
`.\mvnw.cmd -B test`: 240 tests, 0 failures. Off-screen script (simulated clicks and keys, sound muted): agent control,
pause, speed, all 4 levels x 4 algorithms (same results as before), player mode, and screenshots at 1320x780 and the
smallest window. Not checked: a person at the real window. Known: at the smallest window the top-left card and the top
bar overlap (this layout is unchanged).

## Final check before submission (2026-12-05)
- Fresh clone (no personal character files): `.\mvnw.cmd -B clean test`, 240 tests, 0 failures. `BenchmarkCli` path
  lengths and expanded-cell counts equal the table in `AI_ALGORITHMS.md` (levels 1-3).
- Code review by the author (no independent reviewer): `search`, `model`, `map`, `rules`, `heuristic`, `metrics`,
  `playback`, `visual` import no JavaFX; the four searches match their documented guarantees.
- Fixed: below about 1150 px of window width the floating boxes covered each other; picking another algorithm in the panel list
  during a walk left the robot walking on the old plan; a monster hit during an automatic walk was not said.
- `.\mvnw.cmd -B test`: 243 tests, 0 failures. Off-screen script: all 4 levels x 4 algorithms (same results as
  before), monster on for levels 2-4 (level 2: all four lose; level 3: DFS loses; level 4: BFS and DFS lose),
  controls, pause, speed, player mode, no box overlap at 964, 1100, 1320 and 1900 px wide.
- Not checked: a person at the real window, sound by ear, the presentation machine. Known and left as is: the old
  prototype classes listed in `ARCHITECTURE.md` are unused; the H hint disappears after one automatic step.

## Iterative Deepening Search (2026-12-05)
Added because the course requirements (CMPS453) ask for BFS, DFS, IDS and A*. Greedy stays. IDS is key and button 5;
keys 1-4 are unchanged. Replay clears at every new depth limit and very long replays run faster; the speech bubble
shows the current limit. The comparison is now measured off the screen thread, and a bar far above the others is cut
and labelled with its real number. `.\mvnw.cmd -B test`: 267 tests, 0 failures. `BenchmarkCli` (levels 1-3): IDS
paths 40 / 28 / 40 (equal to BFS), expansions 1999 / 6260 / 36258. Off-screen script: IDS wins levels 1-3 and loses
level 4 with the monster, like BFS; the other four give the same results as before; no box overlap at 964-1900 px.
Known: on level 3 with the monster switched on, IDS replanning takes roughly 50-130 ms, which may show as a small
stutter. Not checked: a person at the real window.

## Search traces for the course report (2026-12-05)
`TraceCli` prints, for each algorithm, a trace table on the small map `maps/example.txt`, the path, its actions and
cost, expanded nodes and search time; `tests` runs start = goal, invalid input, unreachable goal and the loop in the
example. The search classes are unchanged: `SearchTrace` rebuilds the frontier from the recorded events and fails if
it disagrees with the real search (checked for every level and algorithm). `mvnw.cmd -B test`: 272 tests, 0
failures.

## Hit voices (2026-12-07)
A team character's own recording plays when the monster hits them (PLAY mode only), on top of the normal hit sound.
V or the pause menu button switches the voices off and on; N still mutes everything. Rules and search are unchanged.
`mvnw.cmd -B test`: 275 tests, 0 failures. A forced hit started the right clip for each character (clips replaced by
silence); not yet heard by a person through speakers.
