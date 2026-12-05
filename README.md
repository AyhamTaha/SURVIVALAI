# SURVIVE: AI

A 2D grid-based survival game (Java 21 + JavaFX) that visualizes and compares hand-written search algorithms: BFS, DFS, Iterative Deepening (IDS), A* and Greedy Best-First.

**Status:** playable. Five hand-written search algorithms on a pixel-art survival island: play a hero or watch the AI Agent robot search, explain itself and walk; a chasing monster with replanning; energy and food rules; comparison screen; sound and weather. 267 unit tests. See `docs/PROGRESS.md`, `docs/DEMO_GUIDE.md` and `docs/PROFESSOR_QA.md`.

## Run
Requires JDK 21 (Temurin). In PowerShell:
```
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'; $env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
.\mvnw.cmd javafx:run
```

Command-line benchmark of the algorithms on levels 1-3 (after `.\mvnw.cmd test` or `compile`):
```
java -cp target/classes com.surviveai.metrics.BenchmarkCli
```

Search traces on a small 5x4 example (used in the course report), one table row per expansion:
```
java -cp target/classes com.surviveai.metrics.TraceCli
java -cp target/classes com.surviveai.metrics.TraceCli A*
java -cp target/classes com.surviveai.metrics.TraceCli tests
```
A second argument runs one algorithm on your own map file (`#` wall, `.` floor, `S` start, `E` exit).

## Docs
`docs/PROJECT_PLAN.md`, `ARCHITECTURE.md`, `AI_ALGORITHMS.md`, `GAME_DESIGN.md`, `UI_UX_GUIDELINES.md`, `TESTING_STRATEGY.md`, `DEVELOPMENT_ENVIRONMENT.md`, `PROGRESS.md`, `IMPROVEMENT_BACKLOG.md`, `DEMO_GUIDE.md`, `MANUAL_CHECKLIST.md`, `PROFESSOR_QA.md`, `ASSET_SPEC.md`, `VISUAL_CONCEPTS.md`.

Personal photos and per-person character files (`.character`) are local and git-ignored.

## Credits
World art, monsters, robot, font and sounds: **Ninja Adventure Asset Pack** by [Pixel-boy](https://pixel-boy.itch.io/ninja-adventure-asset-pack) and AAA, released under CC0 1.0 (`src/main/resources/pack/LICENSE.txt`). Only the files the game uses are included.
