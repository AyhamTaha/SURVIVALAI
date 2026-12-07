# CLAUDE.md — SURVIVE: AI permanent project rules

University AI project: JavaFX 2D grid survival game that visualizes and compares BFS, DFS, IDS (iterative deepening, required by the course, added 2026-12-05), Greedy Best-First and A*. The owner is a CS student who must explain every part to their professor — keep code readable, explain what you build, never treat it as a black box.

## Hard rules
- **Java 21 only** (Temurin). No Python/JS/C# in the project. JavaFX 21 for UI. Maven (use `mvnw`), JUnit 5, Git.
- **Search algorithms are hand-written** in `com.surviveai.search`. No search/AI libraries.
- No Minimax/GA/RL or other AI techniques without owner approval.
- `search/`, `model/`, `map/`, `rules/`, `heuristic/`, `metrics/` must **not import JavaFX**. Only `ui/`, `render/`, `playback/` may.
- Movement rules identical for all algorithms: 4-directional, neighbor order Up, Right, Down, Left, unit cost. Heuristic = Manhattan distance.
- DFS is never presented as optimal. Document completeness/optimality honestly.
- Game rules are deterministic and testable. Resource-aware planning (energy/food changing the optimal path) changes the state space — explain it and get approval before implementing.
- Team photos live in `assets/team-originals/` (git-ignored, repo is public). Never commit, push or upload them; derived sprites are committed only with the owner's explicit OK. Characters: Mustafa, Luay, Rawad, Ayham. Their voice recordings (`sprites/characters/<id>.wav`) are private in the same way.
- Assets must be original or properly licensed. Never claim real photos exist; use team photos only with permission.

## Visual direction
The current grid view is a temporary prototype. The final game must look like a polished modern 2D survival game (sprites, animation, environments, modern HUD) — see `docs/UI_UX_GUIDELINES.md`. Keep logic and rendering strictly separated; never hard-code visuals in logic. **Show a design proposal and get the owner's approval before any major visual change.** Approved (2026-12-01, see `docs/DESIGN_PROPOSAL.md`): top-down pixel art (32x32), survival-island theme, stylised pixel heroes for the four team members. Character sprites are git-ignored (`src/main/resources/sprites/characters/`) — the game must still run without them via placeholder characters. No AI image tool without owner approval.

## Workflow
Per milestone: inspect → explain goal → plan → smallest increment → compile → test → review → update docs + `docs/PROGRESS.md` → summarize with limitations. Commit after stable milestones. Never claim tests passed without running them. Never fabricate benchmarks.
Significant new features or architecture changes: record in `docs/IMPROVEMENT_BACKLOG.md` and wait for approval. Small safe improvements are fine.
Ask before: paid services, external accounts/OAuth, destructive git ops (reset/force-push/branch delete), untrusted installs. Never commit secrets.

## Commands (PowerShell; JDK 21 must be first on PATH)
```
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'; $env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test          # compile + all tests
.\mvnw.cmd javafx:run    # run the game
```
Note: an old Java 8 JRE earlier in the machine PATH can shadow JDK 21 in some shells; set JAVA_HOME as above.

## Layout
See `docs/ARCHITECTURE.md`. Package root `com.surviveai`. `visual/` is also JavaFX-free (pure pixel painting). Per-person character specs: git-ignored `src/main/resources/sprites/characters/<id>.character`. Project skills in `.claude/skills/`.
