# Architecture

Tubérculos vs Plagas keeps its game rules in a pure core and treats everything around
them, the screen, the files, the network, as replaceable edges. The rules run the
same way inside the desktop client and inside the server that re-checks a finished
match, which is what lets the server trust a score. See the decision records in
`adr/` for why the backend is one deployable unit and why the rules sit at the
centre.

## Modules

Dependencies point inward: the client and the backend depend on the use cases,
the use cases depend on the rules, and the module that reads files or talks over
the network depends inward on the rules through interfaces the rules own.

```mermaid
flowchart TD
  client["client (desktop presentation)"]
  api["api (REST backend)"]
  validator["match-validator (re-simulation)"]
  application["application (use cases)"]
  domain["domain (game rules)"]
  infrastructure["infrastructure (file and network access)"]

  client --> application
  api --> application
  validator --> domain
  application --> domain
  infrastructure --> application
  infrastructure --> domain
```

## Contexts

The rules module is split into focused areas. Shared value objects (identities,
grid position, seed) sit in a common area the others build on. Content (each level's
map and its waves, as data) is described by interfaces the rules own; the file reader
that fulfils them lives in the infrastructure module. A level is a map file and a wave
file, so adding one needs no code change. The rules trace the path from the map's tiles
and reject a map whose size, path or build spots are wrong.

```mermaid
flowchart TD
  subgraph domain["domain"]
    defense["defense: map, path, build spots, towers, enemies, waves, ticks, match, score"]
    content["content: map and wave data, and the ports that load them"]
    shared["shared: identities, grid position, seed"]
  end
  infrastructure["infrastructure: JSON reader for content/maps and content/waves"]

  defense --> shared
  defense --> content
  content --> shared
  infrastructure -->|fulfils the content interfaces| content
```

## A match

A match is a seed, a set of waves and a list of player commands. Playing those
same three things again produces the same result tick for tick, which is how the
server validates a score. Each tick, due commands apply, the current wave releases
enemies, towers act, enemies advance, and enemies that are stopped or that reach
the central node are settled. Between waves there is build time. A tower can only
stand on one of the level's build spots, and a recorded command that places one
anywhere else is rejected when the match is replayed. Selling a tower frees its spot.
When the central node's integrity reaches zero the match is lost.

## The client

The client draws the level and marks every free build spot with a ring, brighter under
the pointer. Clicking a free spot opens a menu beside it with every tower and its cost;
towers the player cannot afford are locked, and hovering an option shows its range.
Clicking a built tower opens the same menu with its upgrades, target strategy, sell
value and range. The menu's contents come from a model the presenter builds from the
match, so the screen decides nothing; a pick becomes a command only after the match
confirms it is allowed, which keeps every recorded command valid on replay.
