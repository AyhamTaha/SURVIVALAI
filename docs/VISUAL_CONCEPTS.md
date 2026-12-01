# Visual concepts v2 (2026-12-01) — AWAITING OWNER APPROVAL

Why: the owner found the Milestone 9 part 1 slice "too simple and basic". Requirements (owner): top-down 2D pixel art, much more detailed, immersive, polished indie survival look; four recognisable team characters designed individually from their own reference photos (different hair shapes, face, facial hair, clothing); full animation set (4-direction walk, idle, arms, proportions); professional menu, real character-selection screen, better HUD and results; AI panel integrated without distraction. **Nothing below is implemented in the game. No further art is produced until the owner approves.** Existing game logic, algorithms, tests and architecture stay untouched.

## Concept pages (local, git-ignored: `concepts/`)
Built by `concepts/build.ps1` from `concepts/src/` into `concepts/out/`:
| Page | Shows |
|---|---|
| `environment.html` | Island scene: organic shoreline and animated water with foam, sand, dithered grass with flowers/mushrooms/pebbles, dirt path, oak/pine/palm trees, rocks, berry bushes, log, camp (tent, fire, crates), pier and rescue boat with golden flag; soft shadows; golden-hour light, day and night modes (glowing fire, fireflies); HUD (portrait, segmented energy bar, food, level) and the AI view (explored amber cells, cyan frontier, magenta current ring, glowing dashed path) in a slim collapsible drawer |
| `characters.html` | All four characters side by side, front view with idle (breathing + blinking), alternate outfits, hair-design comparison strip, group lineup |
| `ui.html` | Main menu, character-selection screen, results screen (real Level 3 numbers: BFS 325 cells / 40 moves, DFS 129 / 114, Greedy 55 / 48, A* 235 / 40) |

## Character design notes (taken from each person's own photos; owner to verify)
| Person | Design | Outfits |
|---|---|---|
| Ayham | short dark wavy hair, side-swept fringe; neat full beard joined to moustache; thick brows; olive skin | beige linen shirt with open collar and chain; navy zip jacket over white knit tee |
| Luay | brown wavy swept-up hair with long side fringe; one continuous brow line; prominent ears; slimmer face; light moustache and wispy chin beard | white ribbed turtleneck |
| Mustafa | broad jaw, strong build, big smile; short faded sides with tall textured quiff; full groomed dark beard | cream waffle tee with leaf print and black strap; black suit, white shirt, red tie |
| Rawad | big tight dark curls on top, faded sides; thick brows; stubble beard; warm tan skin | cream hoodie with drawstrings; black hoodie |
Each has its own hair construction (cap + side-swept fringe / layered waves with scalloped top and long fringe / cluster of curls / quiff with swept strands), face width, brow style, beard density and build. Honest limit: at ~32x44 pixels likeness comes from hair, beard, brows, build, skin tone and clothing, not photographic facial detail.

## Proposed production plan (after approval)
1. Port the parametric character painter to Java (`CharacterPainter`) so frames are generated at startup from per-person parameter files (hair style, colors, beard, build, outfit). Parameter files stay git-ignored; the generic code is committable. Add 4-direction views (front, back, side), 4-frame walk cycles, idle, eat and win poses.
2. Tiles at 32x32: richer set (3 grass tones, flowers, dirt, sand, shore and water autotiles, cliffs, trees of three species, rocks, bushes, props) with deterministic per-cell variants; shadows and a simple light overlay (day / golden hour / night optional).
3. Screens: main menu, character select, results, new HUD, AI panel as a slim drawer (Tab), all in the same pixel UI style (bundled OFL pixel font).
4. Tests for the new parsers/painter parameters and tile selection; manual screenshot checks; existing 145 tests stay green.
Estimate: 3 to 4 working sessions for the full pass.

## Decisions requested from the owner
1. Environment: approve this direction (or list changes: palette, density, more water/cliffs, other trees, props).
2. Characters: for each of the four, say what to change (hair, beard, brows, build, outfit). Any outfit to add or drop?
3. Chibi proportions (big head, 32x44) vs. more realistic proportions (taller, smaller head).
4. Menu / character-select / results layouts: approve or adjust.
5. AI drawer at the bottom (as shown) or on the side?
6. Day / golden hour / night: keep as an optional atmosphere switch, or one fixed mood?
