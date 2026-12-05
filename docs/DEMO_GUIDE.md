# Demo guide (about 8 minutes)

**Setup (before the audience arrives):** JDK 21 on PATH, then `.\mvnw.cmd test` and `.\mvnw.cmd javafx:run`. Check the speakers (**N** mutes). Close other heavy apps. Optional: `java -cp target/classes com.surviveai.metrics.BenchmarkCli` in a second terminal for the numbers.

**Controls:** arrows / WASD move, **1 2 3 4 5** run BFS / DFS / Greedy / A* / IDS, **Enter** walk the shown path, **H** next-step hint, **Tab** show or hide the AI panel, **Z** zoom, **M** light, **N** sound, **R** reset, **C** centre camera, **Esc** pause (Resume, Restart, How To Play, Main Menu). In AI Agent mode the move keys do nothing: use **1-5** or the buttons at the bottom; **SPEED** sets how fast the robot walks (SLOW helps during a talk). The main menu has **HOW TO PLAY** (**H**). The top bar has the level list and the `ENEMY: ON/OFF` switch.

| Min | Do | Say |
|---|---|---|
| 0-1 | Main menu | "A 2D survival game that is also a window into search algorithms. All of them are written by hand in Java." |
| 1-3 | **AI AGENT** (Level 1). Press **1** (BFS) and let the dots spread; read the speech bubble; the robot walks | "BFS takes the oldest cell from its queue, so it grows layer by layer. It is complete and, with unit costs, optimal." |
| 3-4 | Level 3, press **4** (A\*) | "Read the bubble: f = g + h with real numbers. A\* finds the same 40 moves as BFS but expands 235 cells instead of 325." |
| 4 (extra) | Level 1, press **5** (IDS) | "IDS repeats a depth-limited search with limit 0, 1, 2, ... so it finds a shortest path like BFS, but it expands 1999 cells instead of 94." |
| 4-5 | **R**, press **2** (DFS) and watch it run out of energy | "DFS finds a path, 114 moves instead of 40. It is complete, not optimal, and the energy rules show the price." |
| 5-6 | **Compare all algorithms** | "Same map, same rules, no monster, recording off, median of 31 runs after warm-up. Cell counts are exact; times are only indicative." |
| 6-7 | Level 4 (monster on), press **4** | "The monster chases with A\*. The robot searches again after it moves, first keeping out of its reach. This is replanning, not optimal play against it." |
| 7-8 | Menu, **PLAY**, pick a hero, press **H**, then **3** and **Enter** | "A player can ask for one hint or let an algorithm walk. Greedy looks only at the distance left, so its path is not guaranteed shortest." |

**If something goes wrong:** the game runs without personal character files (built-in Explorer) and without a sound device (it stays silent). If a window is slow, press Z to zoom out. If the view is lost, press C or R.

**Do not claim:** that DFS or Greedy is optimal; that the AI plans around energy or food (it does not, see Q&A); that the robot predicts the monster; that timings are precise.
