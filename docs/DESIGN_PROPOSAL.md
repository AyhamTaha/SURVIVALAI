# Design Proposal — SURVIVE: AI final look (DRAFT for owner approval)

Status: **owner decisions received 2026-12-01 (see "Approved decisions"); nothing in this document is implemented yet.** The current grid view stays until the visual build starts.

## Approved decisions (owner, 2026-12-01)
1. **Art direction A approved:** top-down pixel art, survival-island theme, 32x32 tiles.
2. **Characters:** stylised pixel heroes with likeness cues (hair, facial hair, signature clothing), not photographic faces.
3. **Character sprites are kept out of git** (git-ignored like the photos; the repo is public). Consequence: the game must run without them — the code ships with original placeholder characters and loads the real sprite sheets from `src/main/resources/sprites/characters/` only if present. Tiles, UI art and fonts (non-personal) may be committed.
4. **Still open / default:** no AI image-generation tool is connected or used; pixel art is hand-made/programmatic unless the owner approves a tool later. The in-game AI panel (section 6–7) is approved in principle and scheduled for Milestone 6; its exact layout can be tuned during implementation.

## 1. Concept
Working title **SURVIVE: AI**. Four friends are stranded in a wild, overgrown island; each run they must cross the terrain, grab food to keep their energy up, and reach the extraction point (boat/shelter) before they run out of energy. In AI mode the "brain" (BFS, DFS, Greedy, A*) plans the route, and the player can watch it think.

## 2. Art direction (recommendation: A)
| Option | Look | Effort | Risk |
|---|---|---|---|
| **A. Top-down pixel art (recommended)** | 32x32 tiles, warm limited palette, soft outlines, 4-direction animated sprites, parallax-free; reads clearly at small size so AI overlays stay legible | Medium | Needs a consistent asset set; can be produced with original hand-made/AI-assisted pixel art |
| B. Flat vector "cozy" | Smooth shapes, no outlines, gentle gradients-free colors | Medium | Less "game-like"; sprites from photos harder to keep recognisable |
| C. Hand-painted/semi-realistic | Painterly tiles | High | Too heavy for the timeline; AI overlays hard to read |

Recommendation: **A**, in a "survival wilds" theme: grass, dirt paths, forest, rocks, water, camp. Palette extends the current prototype palette (see UI_UX_GUIDELINES) toward warmer greens, earthy browns, deep teal water, with the existing amber/cyan/red kept for AI overlays and food.

## 3. Environment (replaces maze walls)
Obstacles become terrain: dense trees, boulders, cliffs, deep water. Floor variants (grass, dirt, sand) add life without changing logic: `TileType` stays WALL/FLOOR/FOOD underneath, with a purely visual *theme* layer (variant id per cell, chosen deterministically from the map seed). Food = berries/fruit/fish; exit = boat or lit shelter. Map redesign: open clearings with several routes and dead ends (also fixes the "level 1 can't separate the algorithms" issue, backlog #9).

## 4. Characters (Mustafa, Luay, Rawad, Ayham)
Stylised 32x32 pixel heroes, one per team member, derived from the owner-provided reference photos with recognisable cues only (hair, facial hair, signature clothing) — not photographic faces:
| Character | Likeness cues taken from the references (for owner to confirm) | Outfit palette idea |
|---|---|---|
| Mustafa | short side-swept dark hair, full beard, broad build | dark suit with red tie jacket variant / cream tee |
| Luay | short dark-brown wavy hair, light stubble | white high-neck top |
| Rawad | voluminous dark curly hair, beard | black hoodie |
| Ayham | short dark hair, trimmed beard | navy zip jacket over white tee / beige linen shirt |
Character select screen shows a larger portrait-style pixel bust plus the walking sprite. Sprite spec: 4 directions x 4 walk frames, 2 idle frames, eat, win, lose (about 24 frames per character), PNG sprite sheets, transparent background. Everything is data-driven (`characters.json`: name, sheet, frame size).

## 5. HUD and screens
- **Main menu:** game logo over a slow parallax-free island scene, buttons Start, Characters, Quit.
- **In game (single window):** map centre; top-left character portrait + name; energy bar (colour shifts green→amber→red) and food counter; move counter; right-hand **AI panel** (section 6); bottom hint line.
- **Results screen:** win/lose banner with the character, plus the comparison table of the four algorithms (nodes expanded, path length, time) — Milestone 8.
- Type: one open-licence pixel display font for titles (OFL), a clean sans for numbers and small text. 8-px spacing grid; one shared stylesheet; button states normal/hover/pressed/disabled.

## 6. AI visualization panel (owner requirement, "lightweight, optional, inside the game screen")
Shown/hidden with a toggle (key `Tab` and an "AI" button); the game keeps working with it hidden.
- Algorithm selector (BFS, DFS, Greedy, A*) and a one-line plain-language description + a visible badge "shortest path guaranteed: yes/no".
- Controls: Run, Pause, Step, Step back, Reset, speed slider. Optional "Walk path" to make the character follow the final path using the existing `GameEngine`.
- **On the map (overlays that stay readable on rich terrain):** explored cells = amber translucent tint with a thin outline; frontier = cyan dots/ring; **current node = bright magenta ring**; final path = white glowing line with small direction arrows; colour is never the only cue (shape differs too).
- **Metrics block:** nodes expanded (live), frontier size (live), path length (at end), elapsed time of the search (at end), status line ("expanded (3,4)", "goal found", "no path").
- Legend row under the metrics.

## 7. Recommended smallest-change plan for the AI panel (inspection result)
What already exists and is reused unchanged: `SearchResult` (explored order, recorded `SearchStep`s, `nodesExpanded()`, `pathLength()`, `elapsedNanos`), `SearchAlgorithm.search(problem, true)`, `GridSearchProblem`, `GameEngine`, `GridRenderer`.
New, small, and UI-side only (no change to `search/`, `rules/`, `model/`, `map/`):
1. `playback/SearchPlayback` — **pure Java** cursor over the recorded steps: `step()`, `stepBack()`, `reset()`, `isFinished()`, and a data-only snapshot (explored set, frontier set, current node, path when finished). Unit-testable without JavaFX. (~80 lines + tests)
2. `render` overlay — one method on the renderer that draws a snapshot (explored/frontier/current/path). Reads the snapshot only. (~60 lines)
3. `ui/AiPanel` — side panel with selector, buttons, speed slider, metrics, legend, toggle; a timer drives auto-run. (~150 lines)
4. Small refactor of `ui/App` to host the panel (extract `GameView`); keyboard handling and win logic unchanged.
Not needed: any algorithm change, any new dependency. Size: about 4 new classes, 2 edited. Milestone: **M6** (playback + panel); the metrics comparison table in M8 reuses the same metrics. Risk: low; the playback core is pure Java and fully testable. Known simplification: the frontier view is a set (a state queued twice shows once).

## 8. Asset pipeline and rules
- Folders: `src/main/resources/sprites/{tiles,characters,ui}`, `fonts/`, `css/`; spec file `docs/ASSET_SPEC.md` written on approval.
- Originals only; fonts under OFL; no copyrighted sprites. If AI image generation is used for pixel art, only with the owner's approval of the tool, and outputs are cleaned up manually to the sprite spec.
- **Privacy:** reference photos stay in `assets/team-originals/` (git-ignored, repo is public). Derived pixel sprites are committed only if the owner explicitly agrees (they are stylised but still depict real people).
- Placeholder art keeps gameplay unblocked: the prototype renderer remains until the final renderer is ready.

## 9. Staging
1. M6 (now): AI panel on the *prototype* renderer + this proposal approved. Introduce a small `GameRenderer` interface only if the final renderer needs it.
2. After approval, before M9: asset spec, tile set + one character as a vertical slice (about 1–2 sessions) for owner review.
3. M9: all four characters, HUD, menu, results screen, animations.
Estimated visual work: vertical slice 1–2 sessions; full art/UI pass 3–4 sessions. Optional extras (day/night tint, sound, particles) only if time remains.

## 10. Decisions needed from the owner
1. Art direction A / B / C.
2. Theme (island survival as proposed, or another setting).
3. Character treatment: stylised pixel heroes with likeness cues (proposed) vs. more abstract avatars.
4. May derived sprites be committed to the public repo (or make the repo private first)?
5. OK to use an AI image tool for pixel-art drafts (needs your approval; nothing is connected today)?
