# Game Design

**Concept:** top-down grid survival. Reach the exit, avoid walls, pick up food to restore energy, don't run out of energy.

**Modes (priority):** (1) Autonomous AI — selected algorithm drives the character; (2) Manual — arrow keys/WASD. Human-vs-AI is optional later.

**Tiles:** floor, wall, start, exit, food. Hazards/enemies only after the core is stable.

**Rules (deterministic):** each move costs 1 energy; food restores a fixed amount (capped at max); energy 0 → lose; reaching exit → win. Exact numbers set in Milestone 7 and documented here.

**Controls (AI mode):** algorithm selector, Run / Pause / Step / Reset, speed slider.

**Characters/assets:** original placeholder sprites first; character selection designed as a data-driven list so custom sprites can be added. Real photos only with the owner's permission.

**Playable characters (team, names as given by the owner):** Mustafa, Luay, Rawad, Ayham. Reference photos (owner-provided, used with permission) are stored locally in `assets/team-originals/<name>/` and are **git-ignored** because the GitHub repo is public. Mustafa: 2 photos (black suit with red tie; cream T-shirt), Luay: 1 (white-background portrait), Rawad: 2 (curly hair), Ayham: 2 (navy zip jacket; beige linen shirt). Several photos per person are for studying the likeness. In-game sprites will be stylized pixel-art characters inspired by these references; they preserve each person's recognisable look and are produced in Milestone 9 after the owner approves the style and decides whether the derived sprites may be committed publicly.

**Maps:** text files in `src/main/resources/maps/`; several difficulty levels as time permits.
