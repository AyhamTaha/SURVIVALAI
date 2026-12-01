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

Next: Milestone 3 — player movement and collision (manual mode).
