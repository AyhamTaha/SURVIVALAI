# Asset Specification (Milestone 9 vertical slice)

Direction approved by the owner (2026-12-01): top-down pixel art, survival-island theme, stylised heroes. All art is **original** (hand-authored here), no third-party sprites.

## Format: text pixel art
Sprites are plain text files (`src/main/resources/sprites/*.pix`) so they are readable, diffable and editable without an image editor. Parser: `com.surviveai.pixel.PixelSheet` (pure Java, tested).
```
@palette
. = transparent
g = #5f8f4a
@sprite grass0            (optional flags: mirror = list only the left half; extends <name> = copy another sprite)
gggg gggg gggg gggg       (spaces ignored; one line = one pixel row)
row 14: ...oPPP..PPPo...  (only with extends: replace one row, e.g. a walk frame)
```
Rules enforced by tests (`SpriteSheetsTest`): every sprite is 16x16, every symbol is in the palette, ground tiles have no transparent pixels, the hero front view is left-right symmetric.

## Files
| File | Content | In git? |
|---|---|---|
| `sprites/tiles.pix` | grass0/1/2, tree, rock, food (berry bush), exit (golden flag) | yes |
| `sprites/hero.pix` | generic hero template: front, back, side (facing right) x 2 walk frames; facing left = side mirrored by the program | yes |
| `sprites/characters/<id>.properties` | per-character palette overrides (hair, skin, beard, clothes colors) | **no (git-ignored)** |

## Characters
One shared hero shape; a character changes **colors only** (`Characters`, `CharacterStyle`). Symbols: `o` outline, `H`/`h` hair and highlight, `S`/`s` skin and shade, `E` eye, `b` beard (use the skin color for no beard), `T`/`t` shirt and shade, `P` pants, `B` boots. Neutral built-in: **Explorer** (works with no files). Team characters Mustafa, Luay, Rawad, Ayham use files `mustafa|luay|rawad|ayham.properties`; only **Ayham** exists so far (vertical slice for review). Palette files are git-ignored because the GitHub repo is public (owner decision); a fresh clone shows only Explorer.

## Sizes and rendering
- Base resolution 16x16 per tile and per character, drawn scaled to the tile size with image smoothing off (crisp pixels).
- Tile variant per cell is a pure function of its coordinates (deterministic). Walls: tree, or rock about 1 in 5 cells.
- Walk animation: 2 frames, switched on every successful move; facing follows the last move.
- Overlays (explored, frontier, path, current) are drawn on top of the art unchanged.

## Not yet done (next steps after owner review)
Hair-style variants for Luay (wavy) and Rawad (curly), palettes for Mustafa, Luay, Rawad, main menu with character selection screen, results/menu styling in the same look, idle animation, sound (optional).
