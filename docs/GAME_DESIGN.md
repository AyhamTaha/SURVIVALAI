# Game Design

**Concept:** top-down grid survival. Reach the exit, avoid walls, pick up food to restore energy, don't run out of energy.

**Modes:** PLAY (you steer a hero; 1-5 show an algorithm's search and path from where you stand, H marks only the next step, ENTER walks the path, any move key takes control back) and AI AGENT (a robot searches with the algorithm you pick and walks by itself).

**Tiles:** floor, wall, start, exit, food. One monster on levels 2-4.

**Monster:** moves every second move along an A* path to the walker; a touch costs 15 energy and stuns it for 3 turns. Switch in the top bar; on by default on level 4, unavailable on level 1. Automatic walks and the H hint try to keep out of its cell and the 4 cells around it.

**Stars:** 3 for a shortest route, 2 within 25% of it, 1 otherwise, 0 if the run is lost.

**Looks and sound:** day / golden / night light, fog on level 2, rain on level 3, effects and ambience (N mutes). None of it changes a rule.

**Hit voices:** in PLAY mode, when the monster hits a team character, that person's own recording plays with the hit sound. V or the pause menu switches only the voices off and on. The recordings are private (`sprites/characters/<id>.wav`, git-ignored); without them there is no switch and the game is unchanged.

**Rules (deterministic, implemented in Milestone 7, `rules/GameRules` + `GameEngine`):**
- Defaults: max energy 40, start energy 30, each successful move costs 1, each food item restores 10 (capped at max). Blocked moves (wall / map edge) cost nothing.
- Each food item can be eaten once per run; it disappears when eaten and returns on reset.
- Order for one move: move → pay cost → eat food on the new cell → check outcome. Reaching the exit wins, even with 0 energy left; otherwise energy at 0 loses. Food eaten on the same move can therefore save the player.
- Level 1 is tuned so the shortest path (40 moves, one food at move 24) is survivable with exactly 0 energy; wandering costs energy, so manual play rewards a good route and food detours.
- HUD: energy bar (green / amber / red), energy number, food eaten, move counter, win / lose message.

**Controls (AI panel):** algorithm selector, Run / Pause / Step / Back / Reset, speed slider, Walk path, Compare.

**Characters/assets:** world art and sounds from the CC0 Ninja Adventure pack; heroes drawn by code. Real photos only with the owner's permission, never committed.

**Playable characters (team, names as given by the owner):** Mustafa, Luay, Rawad, Ayham, plus the built-in Explorer. Reference photos stay in `assets/team-originals/` (git-ignored); each person's drawing definition is a local, git-ignored `.character` file.

**Maps:** text files in `src/main/resources/maps/`; several difficulty levels as time permits.
