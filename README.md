# Apothic Penchanting

Penchant's enchanting table, fed by Apotheosis. Forge 1.20.1.

While Penchant's table rework is on, the Apotheosis enchanting table and the Apothic Penchanting Table open Penchant's menu. Enchantments are still applied at level 1. Eterna, Quanta, and Arcana stay on screen while enchanting and while disenchanting. Lapis and books stay in the table when it closes. Bookshelves count at Penchant's lenient range.

The Apothic Penchanting Table is a cosmetic enchanting table. Its recipe is shapeless: an enchanting table and any Apotheosis tome.

| Stat | Effect |
|---|---|
| Eterna | Becomes the book count (`Eterna × 3`). 15 Eterna is a full vanilla table, 45 books. |
| Arcana | Hides rare enchantments below 25, and unique ones below 75, even when a book has revealed them. Enchantments already on the item stay visible. |
| Quanta | Shown on the strip. Used by infusion recipes only. |
| Clues | Reveal more of an unknown enchantment's name. Zero or fewer clues hide the name. |
| Treasure shelf | Adds treasure enchantments to the list, including curses. |
| Filtering shelf | Removes its blacklist. |

A matching infusion recipe adds an Infuse button above the item slot. Its tooltip uses Apotheosis infusion requirement lines.

The library can place an enchantment that is not already on the item, at level 1. It does not raise a level Penchant is already growing.

## Build

Put these jars in `libs/` (they are gitignored):

- `penchant-forge-1.20.1-1.10.jar`
- `Apotheosis-1.20.1-7.4.8.jar`
- `ApothicAttributes-1.20.1-1.3.7.jar`
- `Placebo-1.20.1-8.6.3.jar`

`python scripts/fetch_libs.py` downloads them. `./gradlew runClient` also pulls Patchouli and JEI from Maven.

```bash
./gradlew build
```
