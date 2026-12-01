# Game Design

**Concept:** top-down grid survival. Reach the exit, avoid walls, pick up food to restore energy, don't run out of energy.

**Modes (priority):** (1) Autonomous AI — selected algorithm drives the character; (2) Manual — arrow keys/WASD. Human-vs-AI is optional later.

**Tiles:** floor, wall, start, exit, food. Hazards/enemies only after the core is stable.

**Rules (deterministic, implemented in Milestone 7, `rules/GameRules` + `GameEngine`):**
- Defaults: max energy 40, start energy 30, each successful move costs 1, each food item restores 10 (capped at max). Blocked moves (wall / map edge) cost nothing.
- Each food item can be eaten once per run; it disappears when eaten and returns on reset.
- Order for one move: move → pay cost → eat food on the new cell → check outcome. Reaching the exit wins, even with 0 energy left; otherwise energy at 0 loses. Food eaten on the same move can therefore save the player.
- Level 1 is tuned so the shortest path (40 moves, one food at move 24) is survivable with exactly 0 energy; wandering costs energy, so manual play rewards a good route and food detours.
- HUD: energy bar (green / amber / red), energy number, food eaten, move counter, win / lose message.

**Controls (AI mode):** algorithm selector, Run / Pause / Step / Reset, speed slider.

**Characters/assets:** original placeholder sprites first; character selection designed as a data-driven list so custom sprites can be added. Real photos only with the owner's permission.

**Playable characters (team, names as given by the owner):** Mustafa, Luay, Rawad, Ayham. Reference photos (owner-provided, used with permission) are stored locally in `assets/team-originals/<name>/` and are **git-ignored** because the GitHub repo is public. Mustafa: 2 photos (black suit with red tie; cream T-shirt), Luay: 1 (white-background portrait), Rawad: 2 (curly hair), Ayham: 2 (navy zip jacket; beige linen shirt). Several photos per person are for studying the likeness. In-game sprites will be stylized pixel-art characters inspired by these references; they preserve each person's recognisable look and are produced in Milestone 9 after the owner approves the style and decides whether the derived sprites may be committed publicly.

**Maps:** text files in `src/main/resources/maps/`; several difficulty levels as time permits.
