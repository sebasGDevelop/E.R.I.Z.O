# 3. Build spots per level, and no spy missions

Date: 2026-12-01

## Status

Accepted

Builds on [ADR 0002](0002-hexagonal-mvp.md).

## Context

The first playable build let the player drop a tower on almost any free tile, picked
from a shop bar along the bottom of the screen and placed with a see-through preview
that followed the pointer. After the second and fifth waves the match paused for a spy
mission: a short question whose right answer paid bits and score points.

Playing that build showed three problems:

1. **The missions broke the flow.** Players stopped defending to answer a question, and
   the pause they caused sat in the middle of build time, which is when the game is most
   interesting. The bits and score they paid also made the score depend on something other
   than the defense.
2. **Free placement made levels flat.** With dozens of legal tiles there was little to plan:
   the best tiles were obvious and every level played the same. A level could not express
   "this corner is worth fighting for".
3. **Maps lived in code.** The only level was a grid in a Java class, so a new level meant a
   code change and a new release, although waves were already data.

## Decision

**Remove the spy missions entirely.** There are no mission offers, overlays, answers,
pauses or rewards, and no mission code or content. The score counts only the defense:

```
(wavesCleared*500 + nodeIntegrity*100 + bitsLeft - towersSold*10) * dailyModifier
```

rounded down. The training agents on the weekly leaderboard are rescored with the same
formula.

**Towers stand only on build spots.** Each level marks a fixed set of BUILD tiles, each
within two tiles of the path; every other tile off the path is scenery. The match already
accepted a tower only on a free BUILD tile the player can afford, so its rule and its
command log keep their shape. A recorded command that places a tower anywhere else, inside
or outside the map, fails the replay with a placement error. Selling a tower frees its spot.

**One menu on the spot replaces the shop, the preview and the side panel.** Clicking a free
spot opens a menu beside it listing every tower with its icon, name and cost; towers the
player cannot afford are shown locked, and hovering an option draws its range around the
spot. Clicking a built tower opens the same menu with its upgrades, target strategy, sell
value and range. A click outside, a right click or Escape closes it without recording
anything.

**Levels are content.** A level is `content/maps/<mapId>.json` (id, display name and 8 rows
of 12 tiles) plus `content/waves/<mapId>.json`. The path is traced from the tiles, from SPAWN
to NODE one tile at a time. A map with the wrong size, an unknown tile, a path that branches,
breaks or leaves PATH tiles behind, or no build spots is rejected when it loads, with a
message naming the map and the problem. The loader ignores fields it does not know yet, so
later versions can add more level data to the same file. Map select lists every map the
content provides.

## Consequences

- Build time is only for building, and the score measures the defense alone. Scores from
  before this change are not comparable with scores after it.
- Each level now shapes its own strategy through where its build spots are, and a content
  author can add a level as two data files without touching code.
- Bad level data fails at load with a readable message instead of producing a broken match.
- The replay check is stricter: a hand-edited command log that places a tower off a build
  spot is rejected, as is one that places it outside the map.
- The client lost three widgets and gained one menu whose contents are worked out by a tested
  model, so the screen still decides nothing.
- Fewer legal tiles means the balance of each level depends on its spots; every level needs
  play-testing, and a level that is too easy or too hard is tuned by editing its map file.
