---
name: javafx-ui-conventions
description: UI conventions for SURVIVE: AI JavaFX code. Use when editing com.surviveai.ui, render, playback, CSS or assets.
---

- JavaFX only in `ui/`, `render/`, `playback/`. Game logic is called, never embedded.
- Draw the grid on a `Canvas`; keep overlays (explored, frontier, path) as separate layers from tiles.
- Colors/spacing/fonts come from `docs/UI_UX_GUIDELINES.md` and one shared CSS file; no ad-hoc colors.
- Long searches must not block the FX thread; animation via replay (`SearchPlayback`).
- Launch through `Launcher` (not `App`) so classpath launches work.
- Assets original/licensed, under `src/main/resources/{sprites,fonts,css,maps}`.
- Label non-optimal algorithm results in the UI.
