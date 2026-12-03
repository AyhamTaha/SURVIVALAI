# Adventure Upgrade Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn the working prototype into a striking, educational survival game: licensed world art, code-drawn team heroes, an AI Agent robot that narrates its search, an enemy that forces replanning, and sound.

**Architecture:** Logic stays as it is (model, search, rules). Painting stays pure Java in `visual/` and produces pixel arrays; `render/` and `ui/` turn them into JavaFX. New behaviour (narration, agent state, enemy, safe planning) is pure Java with unit tests, and the UI only calls it.

**Tech Stack:** Java 21, JavaFX 21.0.5 (controls + media), Maven wrapper, JUnit 5.

**Spec:** `docs/superpowers/specs/2026-12-03-adventure-upgrade-design.md`

## Global Constraints
- Shell setup: `$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'; $env:Path="$env:JAVA_HOME\bin;$env:Path"`; tests: `.\mvnw.cmd -B test`; game: `.\mvnw.cmd javafx:run`.
- All in-game text is English.
- `search/`, `model/`, `map/`, `rules/`, `heuristic/`, `metrics/`, `visual/` import no JavaFX. Search algorithm classes are not modified.
- Neighbor order Up, Right, Down, Left; unit cost; Manhattan heuristic. DFS and Greedy are never presented as optimal.
- Never commit `assets/team-originals/`, `src/main/resources/sprites/characters/`, exported hero images, or screenshots showing heroes. Before every commit this prints `0`: `git ls-files | grep -ci 'concepts/\|team-originals\|sprites/characters\|docs/screenshots\|\.character'`. No push.
- Only pack files the game uses are copied into the repo, with the CC0 licence and credit. Pack source: `C:\Users\pc\Desktop\SURVIVEAI-assets\ninja\Ninja Adventure - Asset Pack\`.
- Spike references (outside the repo): `C:\Users\pc\Desktop\SURVIVEAI-assets\spikes\` (`Heroes.java`, `heroes_v7.png` approved heroes; `Mock.java`, `Patch.java`, `mock_island.png` approved world look).
- World scale stays 32 px per cell: pack tiles are drawn ×2, heroes ×1. Camera, minimap and movement coordinates do not change.
- Every task ends with the whole suite green (174 tests today) and a local commit ending `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.

## Where this plan differs from the spec
- **No music tracks.** The pack's music is OGG, which JavaFX cannot play. Ambient WAV loops (waves, rain) plus the pack's WAV jingles and effects are used instead. No extra decoder library.
- **Explorer** is drawn by the same hero painter as the team (not a pack character), so all heroes match.
- `visual/` may use `java.awt` / `javax.imageio` for off-screen painting (still no JavaFX, no windows).

## Review Focus
- Fresh clone with no `.character` files: the game starts with Explorer only, every screen works (Task 4, 5).
- A `.character` file without the new keys, or with a bad value: loads with defaults, or is skipped with a message (Task 4).
- Enemy leaves no safe route (corridor): the agent says so and still moves; no freeze, no crash (Task 9).
- Keys 1–4, H, Enter pressed after win/lose, mid-walk, or just before a level switch: ignored or cleanly restarted, never a walk on the old map (Task 7).
- No audio device or unreadable sound: the game runs silently (Task 11).

## File Structure
| File | Responsibility |
|---|---|
| `src/main/resources/pack/**` | Copied pack images and sounds, `LICENSE.txt` |
| `visual/PackFile`, `visual/PackAssets` | Names and pixel loading of pack images |
| `visual/Autotile`, `visual/PackGround`, `visual/PackObjects` | Terrain pixels from tiles |
| `visual/HeroLook`, `visual/PortraitPainter`, `visual/CharacterPainter` | Hero colours/shapes from a spec; portrait; world sprite |
| `rules/Stars` | Result rating |
| `playback/SearchNarrator`, `playback/AgentController` | Explanations; agent state machine |
| `rules/EnemyController`, `rules/EnemySpawn`, `rules/SafePlanner` | Enemy and avoidance |
| `render/RobotSprites`, `render/EnemySprites`, `render/Effects`, `render/PackText` | Drawing only |
| `ui/Sounds` | Audio, fails silently |

---

## Phase 1: world

### Task 1: Pack files and loader
**Files:** Create `src/main/resources/pack/{LICENSE.txt,tiles/,actors/,anim/,items/,font/}`, `visual/PackFile.java`, `visual/PackAssets.java`; Test `visual/PackAssetsTest.java`; Modify `README.md` (credit).

**Interfaces — Produces:** `enum PackFile { FLOOR, WATER, NATURE, DESERT, CAMP, NUT, RIPPLES, FLOWERS, FLAG_RED, ROBOT_WALK, ROBOT_IDLE, ENEMY_IDLE, ENEMY_WALK, ENEMY_HIT; String path() }`; `static Sprite PackAssets.load(PackFile f)` (anchor 0,0; cached).

Sources: `Backgrounds/Tilesets/{TilesetFloor,TilesetWater,TilesetNature,TilesetDesert,tileset_camp}.png`, `Items/Food/Nut.png`, `Backgrounds/Animated/{Water Ripples/SpriteSheet16x16,Flower/SpriteSheet16x16,Flag/FlagRed16x16}.png`, `Actor/Character/RobotGreen/SeparateAnim/{Walk,Idle}.png`, `Actor/Boss/DemonCyclop/{Idle,Walk,Hit}.png`, `Ui/Font/NormalFont.ttf`, `LICENSE.txt`. Destination names have no spaces.

- [ ] Write test `everyPackFileLoads`: for all `PackFile.values()`, `load(f).width() > 0`; plus `load(ENEMY_IDLE)` is 250×50, `load(ROBOT_WALK)` is 64×64. Run; fails (no class).
- [ ] Copy files; implement loader with `ImageIO.read(getResourceAsStream)`; missing resource throws `IllegalStateException` naming the path.
- [ ] Run tests (pass); commit `feat: bundle used CC0 pack art with loader`.

### Task 2: Terrain pixels from tiles
**Files:** Create `visual/Autotile.java`, `visual/PackGround.java`, `visual/PackObjects.java`; Tests `visual/AutotileTest.java`, `visual/PackGroundTest.java`.

**Interfaces — Consumes:** `PackAssets.load`, `TerrainMap`. **Produces:**
- `static int Autotile.col(boolean left, boolean right)`; `static int Autotile.row(boolean up, boolean down)`
- `static int[] PackGround.paint(TerrainMap t, int waterFrame)` — `t.width()*32` × `t.height()*32`, `waterFrame` 0..3
- `static Sprite PackObjects.of(Obj o, int variant, int frame)`, `food()`, `dock(int dx, int dy)`, `boat(int frame)`, `flag(int frame)`; anchors at bottom centre

Rule: col = l&&r?1 : r?0 : l?2 : 3; row = u&&d?1 : d?0 : u?2 : 3 (a flag means "same terrain on that side"; map edge counts as same).
Tiles (tile x,y; 16 px): FLOOR meadow (0,12), tufts (1–4,12); forest (11,12), detail (12–15,12); sand (0,5)/(1,1), detail (1,4); highland (12,15); dirt block origin (0,7); swamp block origin (11,7). WATER sand-shore block (0,0), grass-shore block (0,6), boat (26,0) 2×1. NATURE oak (0,0) and (6,0) 2×2; pine (2,0) 2×2; rock (4–6,14); boulder (16,8) 2×2; bush (0–3,10); flowers (0–2,11); bog (8,12); stump (4,8); food bush (4,17) with NUT on it. DESERT palm (10,4) 2×2. CAMP tent (4,0) 3×3; crate (4,8); fire ring (12,5) 2×2 plus a code-painted 3-frame flame. Ragged-edge pixels between grass types as in `Patch.java`; dock painted with planks and posts.

- [ ] Tests: `autotileRule` (`col(true,true)=1, col(false,true)=0, col(true,false)=2, col(false,false)=3`, same for row); `groundIsDeterministicAndFullyOpaque` (island seed 1, two calls equal, every alpha 255); `waterAnimates` (frames 0 and 2 differ); `everyObjectHasASprite` (all `Obj` except NONE non-blank, plus food/boat/flag/dock(1,0)/dock(0,1)); `levelTextMapsPaint` (all four `PlayableLevels.all()` paint without exception).
- [ ] Implement; run; commit `feat: paint terrain and objects from pack tiles`.

### Task 3: Renderer switches to the new world
**Files:** Modify `render/IslandRenderer.java`, `render/MiniMap.java` (only if its colours depend on old painters).

**Interfaces:** `IslandRenderer` public API unchanged. Four ground images built once (one per water frame, switched about 4 per second). Keep y-sorting, tree fade, footprints, search overlay, path, lighting moods. Add animated flowers on meadow cells chosen with `Noise.hash`, soft shadows under objects.

- [ ] Replace ground/water/object drawing; run tests.
- [ ] Run the game; check all four levels in all three light moods; compare with `mock_island.png`; fix hard square edges, floating objects, wrong anchors.
- [ ] Commit `feat: new island rendering`.

## Phase 2: heroes and screens

### Task 4: Hero painters
**Files:** Create `visual/HeroLook.java`, `visual/PortraitPainter.java`; Rewrite `visual/CharacterPainter.java`; Modify `character/CharacterSpec.java`, `character/CharacterSpecs.java`; local-only edit `sprites/characters/*.character`; Test `visual/PortraitPainterTest.java`, extend `visual/CharacterPainterTest.java`.

**Interfaces — Produces:**
- `CharacterSpec` gains `boolean narrowEyes, boolean longNose` (last components) plus a constructor with the old parameter list passing `false, false`; keys `narrowEyes`, `longNose`.
- `record HeroLook(...)` with `static HeroLook of(CharacterSpec s, int outfitIndex)`: skin/shadow/light and hair/shadow/light colours derived from the spec; face half-width `17 + (headWidth - 6.9) * 2.3`; jaw half-width `13 - jaw * 18`.
- `PortraitPainter.W = 88, H = 92`; `static Sprite paint(CharacterSpec spec, int outfitIndex)`
- `CharacterPainter.frame(spec, outfit, facing, walking, frame, blink)` signature unchanged; `W = 32, H = 64, ANCHOR_X = 16, ANCHOR_Y = 61`; walk frames 0..3 = step A, pass, step B, pass; LEFT mirrors RIGHT.

Port the drawing from `Heroes.java`, replacing every per-person branch by a spec field: hair by `HairStyle`; beard by `BeardStyle`; brows by `uniBrow` / `smirk` / `straightBrows` / default; eyes by `narrowEyes`; nose by `longNose`; mouth by `smile` / `smirk` / default; ears by `bigEars`; clothes by `OutfitType` (all 7, each different front, side and back). No person's name or id appears in painter code.

- [ ] Tests: `portraitHasFixedSizeAndIsNotBlank` (Explorer, 88×92); `everyHairBeardAndOutfitLooksDifferent`; `newFlagsDefaultToFalse` (properties without the keys); `newFlagsChangeThePortrait`; `badEnumValueIsRejected` (`fromProperties` with `hairStyle=NOPE` throws `IllegalArgumentException`; `available()` already skips such files). Existing `CharacterPainterTest` stays unchanged and must pass.
- [ ] Implement; add the two flags to the one local file that needs them; tune local numbers until a locally exported sheet matches `heroes_v7.png`. Export only into the scratchpad.
- [ ] Run tests; commit `feat: code-drawn game heroes and portraits`.

### Task 5: Menus, HUD, results
**Files:** Create `rules/Stars.java`, `render/PackText.java`; Modify `ui/{MainMenuView,CharacterSelectView,GameView,Session}.java`, `resources/css/game.css`; Test `rules/StarsTest.java`.

**Interfaces — Produces:** `static int Stars.of(GameStatus status, int moves, int shortest)`: not WON → 0; `moves <= shortest` → 3; `moves <= shortest * 1.25` → 2; else 1. `PackText.draw(GraphicsContext g, String text, double x, double y, double size)` draws word by word (the pack font has almost no space glyph).

- [ ] Test `starsFollowTheRule` with (WON,40,40)=3, (WON,50,40)=2, (WON,51,40)=1, (LOST,10,40)=0, (PLAYING,0,40)=0.
- [ ] Implement: animated title menu with hero lineup and the line `World art: Ninja Adventure by Pixel-boy & AAA (CC0)`; select screen with portraits and walking preview; HUD portrait and segmented energy bar; results card with stars and portrait. `shortest` comes from one BFS on the level map.
- [ ] Run the game and check every screen, once with the local character folder moved away and then restored. Commit `feat: new menus, HUD and results`.

## Phase 3: AI Agent and teaching

### Task 6: SearchNarrator
**Files:** Create `playback/SearchNarrator.java`; Test `playback/SearchNarratorTest.java`.

**Interfaces — Produces:** `SearchNarrator(SearchResult<Position> recorded, SearchProblem<Position> problem, String algorithmName)`; `String narrate(int expansion, int waiting)` (0 = start line, `total + 1` = outcome line); `int g(Position p)` (-1 if unknown); `List<Position> derivedPath()`.
Derivation: walk `recorded.steps()`; each FRONTIER_ADD after `EXPAND p` sets `parent[s] = p` if `s` is not yet expanded (latest add wins; true for all four algorithms). h = `problem.heuristic`.

Exact lines:
- start: `Starting {name} at ({x},{y}). Looking for the exit.`
- BFS: `BFS takes the oldest cell in its queue: ({x},{y}), {g} moves from the start. {n} cells waiting.`
- DFS: `DFS dives from the newest cell on its stack: ({x},{y}), depth {g}. {n} cells waiting.`
- Greedy: `Greedy picks the cell that looks closest: ({x},{y}), h = {h}. It ignores the {g} moves already paid.`
- A*: `A* expands ({x},{y}): f = g {g} + h {h} = {f}, the lowest on its frontier. {n} cells waiting.`
- found: `Path found: {len} moves after expanding {n} cells.` + ` It is a shortest path.` (BFS, A*) or ` It is not guaranteed to be the shortest.` (DFS, Greedy)
- not found: `No path to the exit. I explored {n} cells.`

- [ ] Tests: `derivedPathMatchesTheAlgorithm` (4 algorithms × 4 levels); `aStarLineShowsRealValues` (3×1 corridor, expansion 2: contains `f = g 1 + h 1 = 2`); `outcomeLinesAreHonest` (DFS ends with `not guaranteed to be the shortest.`); `unreachableGoalSaysSo`.
- [ ] Implement; run; commit `feat: search narration from recorded steps`.

### Task 7: Agent mode and hero assist
**Files:** Create `playback/AgentController.java`, `render/RobotSprites.java`; Modify `ui/{GameView,AiPanel,Session,MainMenuView}.java`, `render/IslandRenderer.java`; Test `playback/AgentControllerTest.java`.

**Interfaces — Produces:** `AgentController(boolean autoWalk)`; `enum State { IDLE, SEARCHING, READY, WALKING }`; `State state()`, `int algorithm()` (-1 none), `boolean choose(int index, boolean gameOver)`, `void searchFinished(boolean found)`, `boolean enter()`, `void cancel()`, `void arrived()`. `AiPanel.runAlgorithm(int index)`, `AiPanel.setListener(Consumer<SearchResult<Position>> onFinished)`, `AiPanel.narration()`. `Session.mode` is `PLAY` or `AGENT`. `FrameState` gains the actor kind (hero or robot), speech text and hint cell.

Behaviour: menu buttons `PLAY` and `AI AGENT`. Keys 1=BFS, 2=DFS, 3=Greedy, 4=A*. Agent mode walks automatically when the search finishes; play mode waits for Enter. H marks only the next cell of the chosen algorithm's path (A* if none chosen) for 2.5 s. A move key, R, level change or game end cancels. Search wave colour per algorithm: BFS blue, DFS purple, Greedy orange, A* green. Speech bubble above the actor and a scrolling log in the drawer. Update the on-screen key hint.

- [ ] Tests: `agentWalksAfterASuccessfulSearch`; `playerModeWaitsForEnter`; `failedSearchReturnsToIdle`; `chooseIsIgnoredWhenGameIsOver`; `chooseRejectsUnknownIndex`; `cancelFromAnyStateGoesIdle`; `enterOnlyWorksWhenReady`.
- [ ] Implement; run tests; play both modes on all four levels with all four algorithms and record results in `docs/PROGRESS.md`. Switch level mid-walk. Commit `feat: AI Agent robot with narration and hero assist`.

## Phase 4: enemy

### Task 8: Enemy rules
**Files:** Create `rules/EnemyController.java`, `rules/EnemySpawn.java`; Modify `rules/GameEngine.java` (add `damage`); Test `rules/EnemyControllerTest.java`.

**Interfaces — Produces:** `void GameEngine.damage(int amount)` (only while PLAYING; energy ≤ 0 → LOST; negative amount throws). `EnemyController(GameEngine engine, Position spawn)`; `Position position()`; `int stunTurns()`; `enum Event { NONE, WAITED, MOVED, HIT, STUNNED }`; `Event afterPlayerMove()`; `void reset()`; constants `DAMAGE = 15`, `STUN_TURNS = 3`, `MOVE_EVERY = 2`. `static Optional<Position> EnemySpawn.choose(GameMap map)`: among walkable cells with Manhattan distance ≥ 8 from start and ≥ 3 from exit, the one closest to the middle cell of the BFS path (ties: smaller y, then x).

Order per player move: if the game is over → NONE. Contact now → HIT. Else if stunned → count down, STUNNED. Else on every second move step along `AStarSearch` to the player; contact after the step → HIT; HIT = `damage(15)` and stun 3.

- [ ] Tests: `movesEverySecondPlayerMove`; `contactCosts15AndStuns3Turns`; `walkingIntoTheEnemyHits`; `hitAtLowEnergyLoses`; `reachingTheExitStopsTheEnemy`; `resetRestoresSpawn`; `sameInputsSameOutcome`; `spawnRespectsDistancesOnAllLevels`; `tinyMapHasNoSpawn`.
- [ ] Implement; run; commit `feat: deterministic chasing enemy`.

### Task 9: Safe planning, replanning, enemy on screen
**Files:** Create `rules/SafePlanner.java`, `render/EnemySprites.java`; Modify `ui/{GameView,Session,AiPanel}.java`, `render/{IslandRenderer,MiniMap}.java`; Test `rules/SafePlannerTest.java`.

**Interfaces — Consumes:** `EnemyController`, `SearchNarrator`, `AgentController`. **Produces:** `record SafePlanner.Plan(SearchResult<Position> result, SearchProblem<Position> problem, boolean avoidedEnemy)`; `static Plan plan(GameMap map, Position from, Position goal, Position enemy, SearchAlgorithm algo, boolean record)` — first with the enemy cell and its 4 neighbours removed from `neighbors` (never removing `from` or `goal`), then, if not found, the plain problem with `avoidedEnemy = false`. `enemy == null` means plain search, `avoidedEnemy = true`.

Behaviour: menu toggle `ENEMY: ON/OFF`; default on for Level 4, unavailable on Level 1; Compare always without. Agent replans without re-animating after each enemy move; bubble says `The enemy moved. Replanning.` or `No safe route. Taking the risk.` Preview text states it ignores the enemy. Dashed danger zone, hit flash and screen shake.

- [ ] Tests: `avoidsTheDangerZoneWhenThereIsAWayAround`; `corridorFallsBackAndSaysSo`; `goalNextToEnemyStaysReachable`; `noEnemyEqualsPlainSearch`; `aStarAgentWithReplanningEscapesLevel4` (simulate with engine + enemy, loop capped at 500 moves, ends WON; if not, tune spawn rule or level 4 energy and keep the other level tests green).
- [ ] Implement; run; play Level 4 in both modes; commit `feat: enemy on screen with replanning`.

## Phase 5: sound, polish, docs

### Task 10: Effects and weather
**Files:** Create `render/Effects.java`; Modify `render/IslandRenderer.java`, `ui/GameView.java`.
Footstep dust, food sparkle, fog on Level 2, rain on Level 3, night campfire glow, glowing animated path. Drawing only; no rule changes. Verify in game that path and frontier stay readable in rain, fog and night. Commit `feat: effects and weather`.

### Task 11: Sound
**Files:** Modify `pom.xml` (add `org.openjfx:javafx-media:${javafx.version}`); Create `ui/Sounds.java`, `resources/pack/sounds/`; Modify `ui/{App,GameView,MainMenuView}.java`.

**Interfaces — Produces:** `enum Sounds.Cue { STEP, FOOD, SEARCH, HIT, WIN, LOSE, CLICK }`; `void play(Cue)`, `void ambient(boolean raining)`, `void stopAll()`, `boolean toggleMute()`. Key N mutes. Every load and play catches failures and stays silent.
Files: `Audio/Sounds/Elemental/Grass.wav`, `Audio/Sounds/Bonus/Bonus.wav`, `Audio/Sounds/Hit & Impact/Hit1.wav`, `Audio/Sounds/Ambient/{Wave,Rain}.wav`, `Audio/Jingles/{Success1,GameOver}.wav`, two from `Audio/Sounds/Menu/`.

- [ ] Test `ui/SoundFilesTest.everyCueFileExists` (resource lookup only, no audio started).
- [ ] Implement; run; check mute and menu→game→menu stops loops. Say plainly in the report that audibility needs the owner's ears. Commit `feat: sound effects and ambience`.

### Task 12: Cleanup, docs, final check
**Files:** Delete `visual/{GroundPainter,ObjectSprites,Decor,DecorItem}.java` only if grep shows no remaining use, with their cases in `PaintingTest`; Modify `README.md`, `docs/{ARCHITECTURE,AI_ALGORITHMS,GAME_DESIGN,UI_UX_GUIDELINES,TESTING_STRATEGY,DEMO_GUIDE,PROFESSOR_QA,PROGRESS,IMPROVEMENT_BACKLOG}.md`, spec section 5 and 1 to match the differences above.

Professor Q&A must cover: why the enemy rule is replanning and not optimal play, how narration values are derived, and where the art comes from.

- [ ] Full test run, `.\mvnw.cmd -B clean test`; record the real count.
- [ ] Play through every level in both modes, Compare window, manual play, win and lose cards; list anything not checked.
- [ ] Privacy check prints `0`; commit `docs: adventure upgrade`.
