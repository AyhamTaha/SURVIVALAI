# SURVIVE: AI

A 2D grid-based survival game (Java 21 + JavaFX) that visualizes and compares four hand-written search algorithms: BFS, DFS, Greedy Best-First and A*.

**Status:** Milestones 1-8 done (grid game, four search algorithms, in-game AI panel, energy and food, comparison screen). See `docs/PROGRESS.md`.

## Run
Requires JDK 21 (Temurin). In PowerShell:
```
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'; $env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
.\mvnw.cmd javafx:run
```

Command-line benchmark of the four algorithms on all levels (after `.\mvnw.cmd test` or `compile`):
```
java -cp target/classes com.surviveai.metrics.BenchmarkCli
```

## Docs
`docs/PROJECT_PLAN.md`, `ARCHITECTURE.md`, `AI_ALGORITHMS.md`, `GAME_DESIGN.md`, `UI_UX_GUIDELINES.md`, `TESTING_STRATEGY.md`, `DEVELOPMENT_ENVIRONMENT.md`, `PROGRESS.md`, `IMPROVEMENT_BACKLOG.md`.
