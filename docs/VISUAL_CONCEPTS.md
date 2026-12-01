# Visual concepts (2026-12-01) — v3 AWAITING OWNER APPROVAL

History: v1 (flat prototype) and the first pixel-art slice were rejected as too basic. **v2** (pixel-art direction, island theme, stylised heroes) was **approved in direction** by the owner, who asked for a higher quality level. **v3** (this document) answers that feedback. **Nothing in v3 is implemented in the game yet.** The complete art system and the remaining assets wait for the owner's approval of v3. Game logic, the BFS/DFS/Greedy/A* implementations and all 145 tests are untouched.

## Owner feedback on v2 and how v3 answers it
| Feedback | v3 response |
|---|---|
| Ayham not recognisable enough | New hair (textured top, short sides, fringe to one side), thicker arched brows, narrower face, neat full beard rising along the cheeks to the sideburns, linen shirt with chain |
| Mustafa's beard too long | Reduced to a faint short stubble (almost invisible); smile, broad jaw and quiff kept |
| Luay and Rawad: keep | Same hair designs (waves + unibrow + ears; tight curls), rescaled to the new proportions |
| More natural proportions | About 3.3 heads tall (head 17 px of 55) instead of about 2.2; arms, longer legs, shoes |
| Richer, varied island map | Generated 30x18-tile island with six biomes (pine/oak forest, flower meadow, rocky highlands, swamp with bogs, palm beach, lagoon + pond), natural dirt trail, camp, dock and boat; irregular dithered blending between areas, decor per biome |
| Atmosphere and animation | Swaying trees and grass, animated water with foam, butterflies, drifting leaves, cloud shadows, campfire smoke, golden hour / day / night with fireflies |
| AI panel on the side, collapsible, map as focus | Side drawer (Tab or button), animated collapse; map takes full width when closed; minimap; HUD stays small |
| Preserve algorithms, visualization reflects real execution | The concept page runs the four algorithms with the project's rules (same neighbor order, goal test on expansion, tie-breaking) step by step, plus the energy rules; numbers match the Java behaviour |

## Concept pages (local, git-ignored `concepts/`; rebuilt with `concepts/build.ps1`)
- `game.html` — the full game screen: island map (zoom x3 / x2 / x1), HUD (portrait, energy segments, food, moves), minimap with biome colors, survivor and lighting switches, **AI panel on the right**: algorithm tabs, plain-language description, "shortest guaranteed", Run / Back / Step / Reset, speed, Walk the path, live metrics (cells expanded, frontier, path length, energy check), legend, and a Compare-all-four table.
- `characters.html` — four characters, outfits, change notes, hair/face strip, lineup with idle animation.
- `ui.html` — main menu, survivor selection (cards + large preview + outfit buttons), results screen with real Level 3 numbers.
- Previews: `concepts/previews/v3-*.jpg`.

## Review of the current implementation and recommended improvements
What exists (from the code): logic grid (`GameMap`: WALL/FLOOR/FOOD) → `GridRenderer` draws one 16x16 tile per cell (3 grass variants, tree or rock for every wall), flat hero template recolored per character (`CharacterStyle` palettes), AI panel already on the right (`BorderPane.setRight`, toggled with Tab, fixed 270 px, no animation), overlay of explored/frontier/path, energy HUD, 3 levels as text maps.
Gaps against the target: no terrain types, blending or water; walls are all the same object; no depth (shadows, canopies overlapping), no decor, no ambient animation; characters share one shape; menu and character screen are missing; levels are corridor or random test maps.
Recommended (smallest practical changes, architecture kept):
1. **Visual layer separate from logic**: add a `visual` package with `TerrainMap` (ground type per cell, object kind per obstacle cell, decor), built from the level data. `GameMap`, `GameEngine`, search and rules do not change. Obstacle cells keep meaning "WALL" for the logic; only how they look changes (tree, rock, bog, water, tent).
2. **Island levels**: replace the random test maps with generated or hand-checked island levels (like the concept: forest, meadow, highlands, swamp, beach, lagoon), each verified solvable by BFS and calibrated so the shortest path survives (the same checks `LevelsTest` already does); keep the old levels for tests.
3. **Renderer**: new `IslandRenderer` implementing the current drawing contract (map + player + `PlaybackSnapshot` overlay); keep `GridRenderer` as the fallback. Draw order: ground, decor, AI underlay, y-sorted objects and characters, AI path, atmosphere. Camera that follows the hero for bigger maps and zoom levels.
4. **Characters**: `CharacterPainter` generates sprites from per-person parameter files (hair style, beard, build, outfit colors); 4-direction walk (4 frames), idle, eat and win poses. Parameter files git-ignored; generic code committable.
5. **Screens**: main menu, survivor selection, results and HUD in JavaFX (CSS + canvas) in the concept's style; AI panel as an animated collapsible side drawer.
6. **Tests and checks**: parser/painter parameter tests, terrain derivation tests, level solvability and calibration tests; all existing tests stay green; screenshot checks for visuals.
Performance: the concept renders a 256x218 view each frame in a browser; in JavaFX the static ground is pre-rendered once per level and only water, objects and overlays are redrawn.
Estimate for the full pass: 4 to 5 working sessions (visual layer + renderer 1-2, characters 1-2, screens 1, levels and polish 1).

## Honest limits
- At about 32 x 55 pixels, likeness comes from hair shape, brows, facial hair, face width, build, skin tone and clothing, not photographic detail.
- The concept shows front-view characters only; side/back views and walk cycles are produced after approval.
- The concept map is a generated example; final levels will be checked and tuned (solvability, energy, interesting routes).

## Decisions requested from the owner
1. Characters: any change per person (hairline, fringe direction, beard edge, outfit colors)? Is Ayham now close enough?
2. Environment: approve the island look (biomes, density, palette) or list changes (more water, more cliffs, different trees, props).
3. Screens: approve menu, survivor selection, results, HUD and the side AI panel (collapsible, Tab).
4. Go-ahead for the full implementation (4 to 5 sessions) in the order above.
