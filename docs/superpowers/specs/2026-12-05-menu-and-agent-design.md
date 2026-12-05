# Menu, AI Agent control and silver robot (approved 2026-12-05)

## Why
Owner play test: the main menu looks dull; in AI Agent mode the robot behaves like just another hero (the AI panel's
Run button shows a search but the robot does not walk, and the arrow keys drive it); the green robot disappears into
the trees.

## Approaches for the menu
- **A (chosen):** centred title, short "about" paragraph, two large cards (PLAY, AI AGENT), How To Play and Quit.
- B: restyle the existing left-hand list. Cheaper, small visible change.
- C: night campfire scene with buttons below. Atmospheric, buttons less prominent.

## What changes
1. AI Agent: any way of starting a search (keys 1-4, new on-screen buttons, panel Run/Step) ends with the robot
   walking by itself. Move keys do not drive the robot. PLAY mode keeps keys and Enter as before.
2. Robot recoloured to steel silver in code (pack art unchanged on disk).
3. Main menu A with an About paragraph; keyboard: Left/Right, Enter, H, Esc.
4. How To Play overlay (menu and pause menu).
5. Pause menu on Esc / MENU: Resume, Restart, How To Play, Main Menu.
6. Robot speed: SLOW / NORMAL (as before) / FAST.
7. Result card on a loss says why, from real counts.

## Not changed
Search algorithms, movement and energy rules, monster rules, heroes, levels.

## Tests
Pure logic is test-first (AgentController, WalkSpeed/MoveAnimator, robot colours, LossReason). JavaFX screens are
checked with an off-screen script (simulated clicks, keys and time).
