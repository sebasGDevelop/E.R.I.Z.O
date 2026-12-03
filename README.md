# Tubérculos vs Plagas

A 3D tower defense game for all ages, rendered with a fixed isometric camera.

Hedgehog agents of the E.R.I.Z.O. agency run a server farm that is a real farm. They plant
tubers fitted with gadgets to defend the Central Node, a tree house full of servers, from
bugs that arrive in waves along a dirt furrow with the network cable running through it.
Each level marks its build spots: click one to plant a tuber, then click it to upgrade it,
change its target or dig it up. The bugs are friendly; they are never destroyed, only
sprayed clean and sent off. Between waves there is build time, and nothing else interrupts
the game.

The simulation is deterministic and tick based: the same seed and the same list of
commands always produce the same result.

## Features

- Treehouse Grove, the garden at the foot of the server tree house, with ten build spots along the furrow and eight waves of bugs.
- Four tubers: Spike Wall (a spiked potato), Scanner Lens (a potato with a magnifying lens), Honeypot (a cassava in a pot of honey) and Traffic Valve (a sweet potato with an irrigation valve), each with upgrades and digging up.
- Four bugs: Wormy (a worm), Trojy (a beetle in a wooden-horse shell), Phisher (a moth with a fishing rod) and Buzz Cloud (a buzzing cloud of mosquitoes), each with its own behavior.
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
