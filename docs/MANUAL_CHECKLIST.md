# Manual checklist before submitting (about 15 minutes)

Run on the machine you will present on, with speakers on. Tick each line; note anything odd with a screenshot.

## Start
- [ ] `.\mvnw.cmd -B clean test` ends with BUILD SUCCESS.
- [ ] `.\mvnw.cmd javafx:run` opens the main menu; your hero art is there (not only the placeholder).
- [ ] Menu: arrows and Enter, mouse, HOW TO PLAY (H) and back, QUIT.

## Play mode
- [ ] Each team hero can be chosen; both outfits look right.
- [ ] Level 1: walk with arrows and with WASD; walls block; berries give energy.
- [ ] Press 4, wait for the path, press Enter. Try 5 (IDS) too: its replay takes about 40 seconds. Press H for a hint.
- [ ] Win once (NEXT LEVEL works) and lose once (the card explains why).

## AI Agent mode
- [ ] Levels 1-4 with keys 1-5 and with the buttons: the robot walks by itself.
- [ ] Arrow keys do not move the robot.
- [ ] SPEED: SLOW, NORMAL, FAST all look smooth.
- [ ] AI panel: Run, Pause, Step, Back, Reset, speed slider.
- [ ] Level 4 with the monster: it chases; 3 GREEDY and 4 A* escape; 1 BFS, 2 DFS and 5 IDS lose.
- [ ] Compare all algorithms opens the table and both charts.

## Everything else
- [ ] Esc pauses; Resume, Restart, How To Play, Main Menu.
- [ ] Sound is pleasant; N mutes and unmutes. Rain on level 3.
- [ ] Z zoom, M light, Tab panel, C camera, R reset, ENEMY ON/OFF.
- [ ] Resize the window small and maximised: nothing covers anything.
