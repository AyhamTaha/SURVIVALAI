# Demo guide (about 8 minutes)

**Setup (before the audience arrives):** JDK 21 on PATH, then `.\mvnw.cmd test` (shows 174 green tests) and `.\mvnw.cmd javafx:run`. Close other heavy apps. Optional: `java -cp target/classes com.surviveai.metrics.BenchmarkCli` in a second terminal for the numbers.

**Controls:** arrows / WASD move, **Tab** show/hide the AI panel, **Z** zoom, **M** light (day / golden / night), **R** reset level, **C** centre camera, **Esc** menu.

| Min | Do | Say |
|---|---|---|
| 0-1 | Main menu â†’ choose a survivor â†’ Confirm | "A 2D survival game where the player is also the subject of an AI study: four search algorithms plan the way to the boat." |
| 1-2 | Pick **Level 4 - Island** in the top-bar dropdown (Quick Play starts on Level 1; the AI panel is open by default, Tab hides it). Play a few moves by hand; point at HUD energy, food, moves | "Every move costs 1 energy, berries give +10. Game rules are deterministic and live in `GameEngine`, not in the UI." |
| 2-4 | Tab â†’ pick **BFS** â†’ Run (slow slider) â†’ note explored cells, frontier, path | "BFS expands layer by layer; complete and optimal for unit cost." |
| 4-5 | Reset â†’ **A\*** â†’ Run â†’ compare counts with BFS â†’ **Walk path** | "A* adds Manhattan distance to the exit; same optimal path, fewer cells expanded. The hero walks exactly the path the AI found." |
| 5-6 | Level 3 â†’ **DFS** â†’ Run | "DFS finds a path but a much longer one (114 moves vs 40); it is complete, not optimal, and may run out of energy." |
| 6-7 | **Compare all algorithms** | "Same map, same rules, recording off, median of 31 runs after warm-up. Cell counts are exact; times are indicative only." |
| 7-8 | Press M for night, then close; show tests / architecture slide | "Search code has no JavaFX and no art knowledge; 174 unit tests cover it." |

**If something goes wrong:** the game runs without personal character files (built-in Explorer). If a window is slow, press Z to zoom out. If the screen is lost, press C or R.

**Do not claim:** that DFS or Greedy is optimal; that the AI plans around energy or food (it does not â€” see Q&A); that timings are precise.
