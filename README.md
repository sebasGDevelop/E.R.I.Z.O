<p align="center">
  <img src="assets/ui/brand/rotulo.png" width="650" alt="Tubérculos vs Plagas">
</p>

Defiende la huerta con papa criolla, ibia, cubio y chugua. En cada nivel tienes ocho oleadas para impedir que los gusanos, escarabajos, gorgojos y avispas alcancen el núcleo azul.

**[Descargar el instalador para Windows de 64 bits](https://github.com/sebasGDevelop/E.R.I.Z.O/releases/latest/download/Tuberculos-vs-Plagas-Setup.exe)**

## Cómo jugar

1. Descarga y abre **Tuberculos-vs-Plagas-Setup.exe**.
2. Completa la instalación y abre el acceso directo **Tubérculos vs Plagas** del escritorio o del menú Inicio.
3. Pulsa **Jugar** y elige **El huerto**. El tutorial te guía durante la primera siembra.

El instalador incluye Java y no necesita permisos de administrador. Si Windows SmartScreen aparece porque la versión aún no está firmada, selecciona **Más información** y **Ejecutar de todas formas**. Se requiere una tarjeta gráfica compatible con OpenGL 3.2.

La campaña funciona sin conexión. Al ganar abres la siguiente huerta en todas las dificultades. El juego guarda en tu equipo las fichas de la enciclopedia, las estrellas y tu récord por nivel y dificultad.

![El camino entre El huerto, La bodega y Las copas](assets/ui/maps/campaign.png)

## La primera siembra

Busca una curva del camino y siembra allí una papa criolla. La ibia frena a las plagas con polen, el cubio revela a los gorgojos y la chugua dispersa los enjambres de avispas. Puedes abrir la enciclopedia durante una oleada. El reloj se detiene mientras lees.

En **Clásico** juegas las oleadas originales y puedes participar en la clasificación semanal si conectas una cuenta al servidor. **Difícil** empieza con menos bits y grupos más numerosos. En **Extremo** las plagas llegan más juntas y reciben más refuerzos en las últimas oleadas.

| Control | Acción |
| --- | --- |
| Clic en un círculo | Sembrar |
| Clic en un tubérculo | Mejorar, elegir objetivo o vender |
| Clic derecho | Cerrar el menú de siembra |
| Q y E | Girar la cámara |
| Rueda del ratón | Acercar o alejar |
| Esc o P | Pausar y continuar |
| F11 | Alternar entre ventana y pantalla completa |

## Desarrollo

Con el JDK 21, ejecuta `./gradlew :client:run` desde la raíz del proyecto. Para generar el instalador en Windows x64, instala el JDK 21 de [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=21) y [WiX Toolset 3.14](https://github.com/wixtoolset/wix3/releases), configura `JAVA_HOME` con Temurin y ejecuta `.\gradlew.bat :client:windowsInstaller`. El resultado queda en `client/build/distributions/windows-x64/Tuberculos-vs-Plagas-Setup.exe`. Puedes indicar otra versión con `-PgameVersion=1.1.0`.

La tarea `:client:windowsZip` conserva la distribución portátil con Java incluido. La tarea `:client:distZip` genera una distribución para desarrollo que requiere Java instalado.

La documentación técnica de los módulos y de los servicios opcionales se encuentra a continuación.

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
| `client`          | libGDX 3D desktop client with a rotatable isometric camera.                  |
| `api`             | REST service that serves content and validates scores.                   |
| `match-validator` | Service that re-simulates matches to confirm reported scores.            |

## Development requirements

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
finished Classic matches to the API and show its leaderboards; without them, or when the login fails,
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
