# UI/UX Guidelines (proposal — to be prototyped before full UI)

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
