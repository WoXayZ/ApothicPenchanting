# Apothic Penchanting

Penchant's enchanting table, fed by Apothic Enchanting. NeoForge 1.21.1.

While Penchant's table rework is on, the vanilla table, the Apothic table, the Enchanting Table of the Raven, and the Apothic Penchanting Table open Penchant's menu. Enchantments are still applied at level 1. Eterna, Quanta, and Arcana stay on screen while enchanting and while disenchanting. Lapis and books stay in the table when it closes. Bookshelves count at Penchant's lenient range.

The Apothic Penchanting Table is a cosmetic enchanting table. Its recipe is shapeless: an enchanting table and any Apothic tome.

| Stat | Effect |
|---|---|
| Eterna | Becomes the book count (`Eterna × 1.5`). 30 Eterna is a full vanilla table, 45 books. |
| Arcana | Hides rare enchantments below 25, and unique ones below 75, even when a book has revealed them. Enchantments already on the item stay visible. |
| Quanta | Shown on the strip. Used by infusion recipes only. |
| Clues | Reveal more of an unknown enchantment's name. Zero or fewer clues hide the name. |
| Treasure shelf | Adds treasure enchantments to the list, including curses. |
| Filtering shelf | Removes its blacklist. |

A matching infusion recipe adds an Infuse button above the item slot. Its tooltip uses Apothic's infusion requirement lines. On the Raven table, the three bars are sliders, including with the scroll wheel.

The library can place an enchantment that is not already on the item, at level 1. It does not raise a level Penchant is already growing.

Penchant writes an enchantment onto an Apothic tome instead of turning the tome into an enchanted book. Apothic then marks that tome as a bugged item. Right-click it in the air to turn it into an enchanted book.

## Build

Put these jars in `libs/` (they are gitignored):

- `penchant-neoforge-1.21.1-1.9.1.jar`
- `ApothicEnchanting-1.21.1-1.6.0.jar`
- `ApothicAttributes-1.21.1-2.10.1.jar`
- `Placebo-1.21.1-9.9.2.jar`

`./gradlew runClient` also expects `Apotheosis-1.21.1-8.6.0.jar` and `ApothicSpawners-1.21.1-1.4.0.jar` in `libs/`. JEI is pulled from Maven.

```bash
./gradlew build
```
