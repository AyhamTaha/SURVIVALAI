# SURVIVE: AI — Adventure Upgrade (design)

Date: 2026-12-03. Status: **approved and implemented.** Where the build differs from the first text, the section says so.

## Intent
The current game works but looks and feels thin. Make it both a **fun, striking game** and a **teaching tool**: it should catch the eye of the professor and classmates, and make BFS, DFS, Greedy Best-First and A* easier to understand. The four team members must be **recognisable** as heroes. All in-game text is **English**.

## Goals
1. Much richer graphics, colour, detail, effects and sound.
2. Heroes that are clearly the real people.
3. An AI Agent robot that shows its search, then walks by itself, and explains what it does.
4. The player can also apply any algorithm to their own hero.
5. A red enemy that makes the island dangerous and forces replanning.

## Non-goals / anti-goals
- No rewrite: model, rules, search and playback stay; existing tests keep passing.
- No Minimax, reinforcement learning, genetic algorithms or search libraries.
- Failure would be: pretty but the algorithms are harder to follow; a "smart" enemy we cannot explain; personal photos or portraits in the public repo; any non-English text in the game.

## Constraints
Java 21, JavaFX 21, Maven, JUnit 5. Logic packages stay JavaFX-free. Public repository.

## Approaches considered (art)
| Approach | Gain | Cost |
|---|---|---|
| **A. Licensed pack for the world + our own heroes (chosen by owner)** | Big jump, heroes stay ours | Heroes must be matched to the pack |
| B. Redraw everything in pack style | Most consistent | Likeness is lost |
| C. Keep our world, add only enemy/effects/audio | Least work | Map barely improves |

Pack: Ninja Adventure by Pixel-boy and AAA, CC0 (16x16). Only the files the game uses are copied into `src/main/resources/pack/` with its licence; credited in the README and an in-game credits line. The full download stays outside the repo.

## 1. Heroes
- **Stylised game characters, drawn entirely by code. No photo pixels.** (A first spike that shrank the photo heads was rejected by the owner: recognisable, but it looked pasted on.) The reference photos are only studied to choose each person's shapes and colours: hair, face, brows, eyes, beard, outfit.
- **Portraits (about 88x92)** with cel shading and dark outlines, for character select, HUD, dialogue and results.
- **World heroes (about 32x48, drawn at half the pack pixel size):** the same look in chibi form, with front, side and back views and a walk cycle.
- The generic drawing code may be committed; each person's definition and any exported sprite stay **local and git-ignored**. Without them the game uses a pack character as "Explorer".
- Honest limit: likeness comes from a handful of features, so it is a game version of the person, not a photograph.
- *As built:* portraits are 88x92 and world heroes 32x64 canvases.
- The owner approves a prototype sheet before the heroes go into the game. No upload to any external or AI image service.

## 2. World and look
- Terrain from pack tiles with auto-tiled edges (water, sand, dirt, swamp) so no hard squares; trees, rocks, palms, camp, dock and boat; animated water, waterfall, flowers and flags.
- Light: day / sunset / night, campfire glow, soft shadows, vignette, weather (rain, fog) on some levels.
- Effects: footstep dust, food sparkle, hit flash and screen shake, search "wave" with a colour per algorithm, glowing animated path.
- UI: pack font and panels; animated main menu, character select with portraits, HUD, results with stars.
- The logic grid stays the truth; art is derived from it. New auto-tile mask logic is pure Java in `visual/` with tests; drawing stays in `render/`.

## 3. Play modes
- **Play:** you control your hero. Keys 1–4 show that algorithm's search and path from where you stand; **H** shows only the next step; **Enter** lets your hero walk the shown path. Any move key takes control back.
- **AI Agent:** a robot is the character. Pick 1–4: it animates the search, then walks by itself. Pause, step and speed controls remain.
- **Narration:** a speech bubble and a log explain each expansion with real values, e.g. for A* "f = g 7 + h 12 = 19, lowest on my frontier". A pure-Java `SearchNarrator` derives g and parents from the recorded steps and h from the heuristic; the search classes are not changed. Tests compare its derived path with the algorithm's path.
- **Compare** keeps today's fair benchmark: same map, no enemy.

## 4. Enemy
- Red one-eyed monster. Rules live in `rules/` (pure Java, deterministic, tested).
- Turn-based: it moves one cell after every **second** player/agent move, along a shortest path found by our A*.
- Touching it costs 15 energy and stuns it for 3 turns. At 0 energy you lose.
- The agent **replans** after the enemy moves: it first searches treating the enemy cell and its 4 neighbours as blocked; if there is no such path, it searches ignoring the danger zone and says so.
- Honest statement for the professor: this is repeated shortest-path search on a changing map. It does **not** predict the enemy and is **not** optimal against it.
- On by choice (menu toggle), default on for Level 4, unavailable on Level 1 (narrow maze), always off in Compare.

## 5. Sound
Effects for steps, food, search, hit, win, lose and clicks; looping waves, or rain on level 3; `N` mutes. Uses the official `org.openjfx:javafx-media` dependency. *As built:* there is **no music**, because the pack's music is OGG only and JavaFX cannot play it.

## Phases (each ends runnable, tested, committed locally)
1. Pack integration and new world rendering.
2. Heroes and portraits, menus and HUD.
3. AI Agent robot, key controls, narration.
4. Enemy and replanning.
5. Sound, effects, weather, polish; update docs, demo guide and Q&A.
Optional later, only if time remains: four-robot race.

If the deadline is close, phases 1–3 are a complete demo on their own.

## Testing
Unit tests for auto-tiling, narrator, enemy rules, replanning (including the no-safe-path case) and level playability; existing suite must stay green; each screen checked in the running game, and reports say what was not checked.

## Left to the builder
Exact tiles, colours, effect timing, narration wording, enemy start cell per level, final balance numbers (15 energy, every second move), which music tracks.
