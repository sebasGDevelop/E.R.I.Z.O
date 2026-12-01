# Hedgehog Firewall

A 3D tower defense game for all ages, rendered with a fixed isometric camera.

Hedgehog agents of the E.R.I.Z.O. agency defend the Central Node, a tree house full of
servers, from friendly malware that arrives in waves along the network cables. Each level
marks its build spots: click one to pick a tower, then click the tower to upgrade it,
change its target or sell it. Malware is never destroyed, only disinfected. Between waves
there is build time, and nothing else interrupts the game.

The simulation is deterministic and tick based: the same seed and the same list of
commands always produce the same result.

## Features

- Treehouse Grove, a level with ten build spots along the path and eight waves of enemies.
- Four towers: Spike Wall, Scanner Lens, Honeypot and Traffic Valve, each with upgrades and selling.
- Four enemies: Wormy, Trojy, Phisher and Buzz Cloud, each with its own behavior.
- A daily challenge shared by everyone, with score, weekly and group leaderboards.
- A player profile with active playtime and achievements.
- Levels and their waves are data files, so new levels need no code changes.

## Adding a level

A level is two files in `infrastructure/src/main/resources/content/`:

- `maps/<mapId>.json`: the id, display name and 8 rows of 12 tiles. Tiles are `.` path,
  `B` build spot, `#` scenery, `S` spawn and `N` the Central Node.
- `waves/<mapId>.json`: the level's eight waves.

The path is traced from the tiles. A map with the wrong size, a path that branches or breaks,
or no build spots is rejected when it loads, with a message naming the problem.

## Modules

The project uses a hexagonal architecture with dependencies pointing inward only.

| Module            | Responsibility                                                           |
|-------------------|--------------------------------------------------------------------------|
| `domain`          | Pure game rules: map, build spots, towers, enemies, waves, ticks, score. |
| `application`     | Use cases built on the domain.                                           |
| `infrastructure`  | Adapters for content files, storage and HTTP.                            |
| `client`          | libGDX 3D desktop client with a fixed isometric camera.                  |
| `api`             | REST service that serves content and validates scores.                   |
| `match-validator` | Service that re-simulates matches to confirm reported scores.            |

## Requirements

- Java 21
- No separate Gradle install needed; use the included wrapper.

## Build and run

Build everything and run the tests:

```
./gradlew build
```

Run the desktop client:

```
./gradlew :client:run
```

Run the API:

```
./gradlew :api:bootRun
```

## License

See the repository for license details.
