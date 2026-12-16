# Tubérculos vs Plagas

A 3D tower defense game for all ages, rendered with a fixed isometric camera.

Hedgehog agents of the E.R.I.Z.O. agency run a server farm that is a real farm. They plant
tubers fitted with gadgets to defend the Central Node, a tree house full of servers, from
bugs that arrive in waves along a dirt furrow with the network cable running through it.
Each level marks its build spots: click one to plant a tuber, then click it to upgrade it,
change its target or sell it. The bugs are friendly; they are never destroyed, only
sprayed clean and sent off. Between waves there is build time, and nothing else interrupts
the game.

The simulation is deterministic and tick based: the same seed and the same list of
commands always produce the same result.

## Features

- Three levels of rising difficulty, all playable from the start: Treehouse Grove (easy), Root Cellar (medium) and Canopy Uplink (hard), each with its own furrow, build spots, starting bits, look and eight waves of bugs.
- Build time before every wave, including the first; when you are ready you can call the next wave early for bonus bits.
- Four tubers: Spike Wall (a spiked potato), Scanner Lens (a potato with a magnifying lens), Honeypot (a cassava in a pot of honey) and Traffic Valve (a sweet potato with an irrigation valve), each with upgrades and selling.
- Four bugs: Wormy (a worm), Trojy (a beetle in a wooden-horse shell), Phisher (a moth with a fishing rod) and Buzz Cloud (a buzzing cloud of mosquitoes), each with its own behavior.
- A daily challenge shared by everyone, with score and a weekly leaderboard per level.
- A player profile with active playtime and achievements.
- Levels and their waves are data files, so new levels need no code changes.

## Levels and waves

Pick a level from the map select screen: each card shows the level's name, difficulty and
how many waves it holds, and every level is open from the start. The three levels are
Treehouse Grove, Root Cellar and Canopy Uplink, ordered easiest to hardest.

Every wave is preceded by build time, wave 1 included, so you always have a moment to plant
and upgrade before the bugs arrive. Once the current wave has finished arriving you can call
the next one early: calling during build time pays two bits for each whole second you skip,
and calling while bugs are still on the furrow starts the next wave on top of them for a flat
bonus. Calling the first wave brings it forward with no bonus, and there is nothing left to
call once the last wave has started.

## Adding a level

A level is two files in `infrastructure/src/main/resources/content/`:

- `maps/<mapId>.json`: the id, display name, difficulty, starting bits, visual theme, 8 rows
  of 12 tiles and any scenery props. Tiles are `.` path, `B` build spot, `#` scenery, `S` spawn
  and `N` the Central Node.
- `waves/<mapId>.json`: the level's eight waves.

The path is traced from the tiles. A map with the wrong size, a path that branches or breaks,
no build spots, a build spot more than two tiles from the path, starting bits too low to afford
a tuber, or a prop off a scenery tile is rejected when it loads, with a message naming the problem.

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

## Development certificates

The API serves only HTTPS, and the match validator accepts only callers that present the API's
client certificate (mutual TLS). Create the local certificates once with
[mkcert](https://github.com/FiloSottile/mkcert) and the JDK's `keytool` (PowerShell 7 runs the
script on Windows, macOS and Linux). Choose the store passwords yourself and keep them in
environment variables or in a `.env` file; `certs/`, `.env` and every keystore are ignored by git.

```
$env:API_KEYSTORE_PASSWORD = '<choose one>'
$env:VALIDATOR_KEYSTORE_PASSWORD = '<choose one>'
$env:VALIDATOR_CLIENT_KEYSTORE_PASSWORD = '<choose one>'
$env:ERIZO_TRUSTSTORE_PASSWORD = '<choose one>'
pwsh scripts/dev-certificates.ps1
```

Start the match validator on `https://localhost:9443` (`VALIDATOR_PORT` changes the port):

```
$env:VALIDATOR_KEYSTORE = "$PWD/certs/validator-server.p12"
$env:ERIZO_TRUSTSTORE = "$PWD/certs/truststore.p12"
./gradlew :match-validator:bootRun
```

Then start the API with its server certificate and the client certificate it shows the
validator. It listens on `https://localhost:8443` (`API_PORT` changes the port) and finds the
validator at `VALIDATOR_URL` (default `https://localhost:9443`):

```
$env:API_KEYSTORE = "$PWD/certs/api-server.p12"
$env:VALIDATOR_CLIENT_KEYSTORE = "$PWD/certs/api-client.p12"
$env:ERIZO_TRUSTSTORE = "$PWD/certs/truststore.p12"
./gradlew :api:bootRun
```

Every submitted match is replayed by the validator on the level's own tiles, build spots and
waves. A match whose replay reaches the claimed score is `validated`; a different score or an
illegal command (a tuber off a build spot, a wave called too early) is rejected with 422. While
the validator cannot be reached, or when the API has no client certificate, matches stay
`pending-validation`.

## API

The REST contract is `api/src/main/resources/openapi.yaml`. The API serves the three levels,
their waves and the tubers, and keeps agents, matches, the daily challenge, per-level
leaderboards and achievements. It stores data in an in-memory H2 database and reloads the
levels and training agents from the bundled content files on every start, so a restart
clears agents and matches. Set `DAILY_CHALLENGE_SECRET` to keep the same daily challenges
across restarts; without it each run picks a random secret.

The desktop client reads levels and waves from the API at `ERIZO_API_URL` (default
`https://localhost:8443/api/v1`) and uses the bundled levels when the API cannot be reached.
It checks the API's certificate against the truststore at `ERIZO_TRUSTSTORE` (for example
`certs/truststore.p12`, opened with `ERIZO_TRUSTSTORE_PASSWORD`), or against the Java
installation's certificates when no truststore is set.
Set `ERIZO_AGENT_ALIAS` and `ERIZO_AGENT_PASSWORD` to a registered agent to log in, send
finished matches to the API and show its leaderboards; without them, or when the login fails,
the game keeps matches and the leaderboard on the device.

Agents register with `POST /agents` (alias, optional group and a password of 8 to 64
characters) and log in with `POST /sessions`, which returns a 15-minute access token and a
7-day refresh token. Every refresh through `POST /sessions/refresh` uses up the refresh token
and returns a new pair. The profile, heartbeats, unlocked achievements and matches need the
access token as `Authorization: Bearer <token>` and belong only to their agent. Each agent may
send 2 heartbeats a minute and submit 10 matches an hour; beyond that the API answers 429
with `Retry-After`. Set `JWT_SECRET` (at least 32 bytes) to keep
tokens valid across restarts; without it each run signs with a random key.

`api/postman/tuberculos-vs-plagas.postman_collection.json` tests every operation against a
running API. Run its folders in order, in Postman or with Newman:

```
npx newman run api/postman/tuberculos-vs-plagas.postman_collection.json
```

To try the contract without the API, start a mock server from it, for example with Prism
(it serves the contract paths without the `/api/v1` prefix):

```
npx @stoplight/prism-cli mock api/src/main/resources/openapi.yaml
```

## Security

See [SECURITY.md](SECURITY.md) to report a vulnerability privately.

## License

See the repository for license details.
