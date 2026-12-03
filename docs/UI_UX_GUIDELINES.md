# UI/UX Guidelines

## Final visual requirements (owner statement, 2026-12-01) — binding
- The current grid/colored-square view is a **temporary prototype** for building and testing the AI. It stays as is until the owner approves a design.
- The final game must have a **modern, polished, visually attractive 2D survival-game identity**, not a plain maze or basic grid puzzle: professional graphics, character sprites, animations, environments and a modern HUD.
- The four team characters (Mustafa, Luay, Rawad, Ayham) are integrated into the final game using the owner-provided reference photos (stored in `assets/team-originals/`, git-ignored, never deleted or altered).
- **Architecture consequence:** game logic (`model`, `rules`, `search`, `map`) must never depend on how things look. All visuals live behind `render/`/`ui/`; swapping the prototype renderer for a sprite/animation renderer must not require touching the algorithms or rules. Visual data (tile themes, sprite sheets, animation frames) is data-driven, not hard-coded in logic.
- **Approval gate:** a written design proposal (style, palette, character treatment, environment, HUD mock-ups) is shown to the owner and approved **before** any major visual change is implemented. The proposal is prepared at the start of Milestone 6 (before the real UI is built around the search playback) and refined in Milestone 9.

## Current look (adventure upgrade, 2026-12-03)
CC0 Ninja Adventure world art at 2x, its pixel font for headlines, code-drawn heroes and portraits, dark slate panels. Each algorithm has its own search colour: BFS blue, DFS purple, Greedy orange, A* green. Frontier, path and current cell are drawn above light and weather so they stay readable. All in-game text is English. The palette table below is the earlier proposal.

Style: modern 2D pixel-art survival, dark slate UI.

## Palette
| Role | Color |
|---|---|
| Background | #23262e |
| Panel | #2f333d |
| Wall | #3b3f4a |
| Floor | #6b8f5a |
| Water/hazard (future) | #3a6ea5 |
| Explored overlay | #f2c14e (translucent) |
| Frontier overlay | #4fc3f7 |
| Final path | #e94f37 |
| Exit / accent | #f2c14e |
| Text | #e8e8e8 |

## System
- 8-px spacing grid; one bundled open-licence pixel font (OFL) plus a readable fallback for small text.
- One shared CSS file for buttons, panels, HUD; states: normal, hover, pressed, disabled.
- Screens: Main menu → Game (map + HUD + algorithm panel + playback controls) → Results/Comparison.
- Never rely on color alone: overlays also differ in pattern/opacity; DFS/Greedy results labelled "not guaranteed shortest".
