# Asset requirements (Release 1, 3D client)

Everything the 3D client needs you to deliver. The client runs on placeholders until each file arrives, so you can hand these over one at a time. Code never references file paths: every asset is reached by an **id** in `assets/manifest.json`. Adding art means dropping the file in and adding one line to the manifest, nothing else.

## Art direction

The game is **Tubérculos vs Plagas**. Hedgehog agents of the E.R.I.Z.O. agency run a server farm that is a real farm: a tree house full of servers with a tuber garden at its foot. They plant tubers fitted with gadgets to defend it from bugs that are also malware. The look is warm, hand-made and friendly; the bugs are cute and leave when sprayed, never scary. Draw everything as original work: no characters, names or shapes copied from an existing game.

Every id, file name, budget and animation clip below is unchanged. What changes is only what each asset looks like. This is the look for each name the code already uses:

| Id in the game | What to draw |
|---|---|
| `tower.spike-wall` (Spike Wall) | A potato whose sprouts grew into hedgehog-like spikes. Hits one bug at a time. |
| `tower.scanner-lens` (Scanner Lens) | A potato with a magnifying lens; its buds (a potato's "eyes") spot disguised bugs and reveal them. |
| `tower.honeypot` (Honeypot) | A cassava (yuca) planted in a pot of honey; the sticky honey slows bugs without attacking. |
| `tower.traffic-valve` (Traffic Valve) | A sweet potato (batata) fitted with an irrigation valve; it sprays an area, slows everything in it and knocks down swarms. |
| `enemy.wormy` (Wormy) | A worm: a basic garden bug. Clip `split`: it splits in two. |
| `enemy.trojy` (Trojy) | A beetle with a shell shaped like a small wooden horse. Tough and slow. Clip `open`: the horse shell opens. |
| `enemy.phisher` (Phisher) | A moth with a fishing rod, disguised as a leaf until revealed. Clip `reveal`: the leaf disguise drops. |
| `enemy.buzz-cloud-member` (Buzz Cloud) | A buzzing cloud of mosquitoes; swarm members are tiny and instanced. |
| `node.central` (Central Node) | The tree house full of servers: the server farm, with the tuber garden at its foot. |
| `agent.mascot` (Agent mascot) | A hedgehog farmer with a straw hat and an E.R.I.Z.O. badge. |
| Bits (currency) | Seeds engraved with a 1 or a 0. |
| `tile.path` (path) | A dirt furrow with the network cable running along it. |

A bug is **disinfected** when it is sprayed and leaves; bugs never die, bleed or look frightening.

## Global rules

| Topic | Rule |
|-------|------|
| Up axis | Y-up |
| Scale | 1 unit = 1 map tile |
| Facing | Model faces +Z |
| Pivot | Center of the feet, on the ground plane |
| File names | kebab-case, e.g. `tower-spike-wall.glb` |
| Textures | PNG, power-of-two, embedded inside the `.glb` |

If a file is missing or an id is absent, the client draws a colored primitive and logs one warning. It never crashes. So nothing here blocks the build; it only replaces a placeholder.

## What the game reads today

Shown in the game now:

- The tuber and bug models, the five base tiles and the Central Node.
- The tuber, bug, upgrade and HUD icons, and both fonts.
- Two sound effects: `sfx.tower.place` and `sfx.enemy.disinfected`.

In the manifest but not played or shown yet: the mascot, the other sound effects and both music tracks. They are safe to deliver; they will be picked up as the client starts using them.

These items arrive with the three-level campaign and are not read yet. You can deliver them now, but they will not show in the game until then, and they are not in the manifest yet:

- Themed models and music (`<id>@<theme>`), see "Levels and their themes".
- Props (`prop.*`).
- Level thumbnails (`icon.map.*`).
- `icon.hud.call-wave` and `sfx.wave.call`, for calling the next wave early.

---

## 1. 3D models — glTF 2.0 binary (`.glb`)

One `.glb` per model, animations and textures embedded. Loaded with gdx-gltf.

### Tubers (4) — fit 1x1 tile, height up to 1.5, textures max 512x512, <= 3k triangles

The towers are tubers with gadgets. Keep each one readable as a plant growing out of its build spot.

| id | File | What to draw | Needed clips |
|----|------|--------------|--------------|
| `tower.spike-wall` | `models/towers/tower-spike-wall.glb` | A potato whose sprouts grew into hedgehog-like spikes; the spikes jab at one bug | `idle`, `build`, `fire`, `upgrade`, `sell` |
| `tower.scanner-lens` | `models/towers/tower-scanner-lens.glb` | A potato with a magnifying lens on a stalk; its buds look around and the lens glints when it reveals a disguised bug | `idle`, `build`, `fire`, `upgrade`, `sell` |
| `tower.honeypot` | `models/towers/tower-honeypot.glb` | A cassava root in a clay pot of honey; honey drips and bugs near it slow down | `idle`, `build`, `fire`, `upgrade`, `sell` |
| `tower.traffic-valve` | `models/towers/tower-traffic-valve.glb` | A sweet potato fitted with a brass irrigation valve; it sprays a fan of water over an area | `idle`, `build`, `fire`, `upgrade`, `sell` |

### Bugs (4) — 0.5–0.7 units tall, textures max 1024x1024

Friendly garden bugs, cute and rounded. They are sprayed clean and walk off; none of them die or look scary.

| id | File | What to draw | Triangle budget | Needed clips |
|----|------|--------------|-----------------|--------------|
| `enemy.wormy` | `models/enemies/enemy-wormy.glb` | A plump, smiling worm | <= 2k | `walk`, `hit`, `disinfected`, `split` |
| `enemy.trojy` | `models/enemies/enemy-trojy.glb` | A slow beetle carrying a little wooden-horse shell on its back | <= 2k | `walk`, `hit`, `disinfected`, `open` |
| `enemy.phisher` | `models/enemies/enemy-phisher.glb` | A moth holding a tiny fishing rod, hidden under a leaf-shaped cloak until revealed | <= 2k | `walk`, `hit`, `disinfected`, `reveal` |
| `enemy.buzz-cloud-member` | `models/enemies/enemy-buzz-cloud-member.glb` | One tiny mosquito of the buzzing swarm | <= 300 (rendered instanced, 12+ on screen) | `walk`, `hit`, `disinfected` |

### Map tiles (5) — flat, <= 500 triangles, textures max 512x512

| id | File | What it looks like |
|----|------|--------------------|
| `tile.path` | `models/tiles/tile-path.glb` | A dirt furrow with the network cable running along it; the lane bugs walk |
| `tile.build` | `models/tiles/tile-build.glb` | A **build spot**: a tilled planting bed, slightly raised, clearly visible and readable from every camera angle. Each map has a few (Treehouse Grove: 10) and tubers grow only on them |
| `tile.blocked` | `models/tiles/tile-blocked.glb` | Flat farm ground (grass, soil, moss). It covers most of the map and must never look plantable |
| `tile.spawn` | `models/tiles/tile-spawn.glb` | Where the cable furrow enters the map; the hole the bugs crawl out of |
| `tile.node` | `models/tiles/tile-node.glb` | Ground under the Central Node, the server tree house with the garden at its foot |

### Central Node and mascot

| id | File | Notes |
|----|------|-------|
| `node.central` | `models/node/node-central.glb` | The tree house full of servers, the server farm itself; the thing you defend |
| `agent.mascot` | `models/agent/agent-mascot.glb` | A hedgehog farmer with a straw hat and an E.R.I.Z.O. badge, ~0.8 units tall, <= 5k triangles, clips `idle`, `cheer`, `worried` |

### Levels and their themes

Release 1 has three levels, all parts of the same farm. Each level names a **theme**, and the game looks for a themed model first (`<id>@<theme>`), then the base model, then a placeholder. So you can deliver one base set that works everywhere, then add themed versions level by level, with no code changes.

| Level | Difficulty | Theme id | Look |
|-------|------------|----------|------|
| Treehouse Grove | Easy | `treehouse-grove` | The garden at the foot of the server tree house: sunny forest floor, moss, ferns, wooden walkways, fireflies |
| Root Cellar | Medium | `root-cellar` | The tuber cellar among the tree's roots: darker and cooler, glowing mushrooms, server racks wired into the roots |
| Canopy Uplink | Hard | `canopy-uplink` | The treetops where the farm's antennas are: thick branches as ground, leaves, antenna dishes, open sky below |

Themed tile variants (optional, same rules as the base tiles):

| Base id | Themed ids |
|---------|-----------|
| `tile.path` | `tile.path@treehouse-grove`, `tile.path@root-cellar`, `tile.path@canopy-uplink` |
| `tile.blocked` | `tile.blocked@treehouse-grove`, `tile.blocked@root-cellar`, `tile.blocked@canopy-uplink` |
| `tile.build` | `tile.build@<theme>` allowed, but a build spot must read as a planting bed on every level |
| `tile.spawn`, `tile.node` | `@<theme>` variants allowed |

File names for themed models: `models/tiles/<theme>/tile-path.glb` and so on.

### Props (scenery, <= 1k triangles, textures max 512x512)

Props sit on scenery tiles, placed by each level file, and have no gameplay role. They are what makes each level look like a working farm; deliver as many as you like. Keep the prop ids that still fit and add farm items freely.

| id | File | Suggested level |
|----|------|-----------------|
| `prop.cable` | `models/props/prop-cable.glb` | All |
| `prop.server-rack` | `models/props/prop-server-rack.glb` | Root Cellar |
| `prop.fern` | `models/props/prop-fern.glb` | Treehouse Grove |
| `prop.stump` | `models/props/prop-stump.glb` | Treehouse Grove |
| `prop.mushroom` | `models/props/prop-mushroom.glb` | Treehouse Grove |
| `prop.root-arch` | `models/props/prop-root-arch.glb` | Root Cellar |
| `prop.glow-mushroom` | `models/props/prop-glow-mushroom.glb` | Root Cellar |
| `prop.antenna` | `models/props/prop-antenna.glb` | Canopy Uplink |
| `prop.leaf-cluster` | `models/props/prop-leaf-cluster.glb` | Canopy Uplink |
| `prop.branch-knot` | `models/props/prop-branch-knot.glb` | Canopy Uplink |

Suggested new farm props to enrich the look (documents only for now; add their ids to the manifest when they are delivered with the campaign): a scarecrow with an antenna on its hat, a seed sack, a watering can, a cable reel, a wheelbarrow, a stack of clay pots.

**Animation note:** clip names must match exactly (lowercase). A missing clip falls back to `idle` (tubers/agent) or `walk` (bugs), so you can ship a static model first and add clips later.

---

## 2. UI icons — PNG 128x128, transparent

Deliver as loose 128x128 PNGs; the client loads each file directly from its manifest path. The client never relies on color alone, so each icon must read as a distinct **shape**.

### Tuber icons (build spot menu)

A tuber the player cannot afford is shown with its icon greyed out and the word "Locked", so no separate lock icon is needed. Draw each one as its tuber-with-gadget silhouette.

| id | File |
|----|------|
| `icon.tower.spike-wall` | `ui/icons/tower-spike-wall.png` |
| `icon.tower.scanner-lens` | `ui/icons/tower-scanner-lens.png` |
| `icon.tower.honeypot` | `ui/icons/tower-honeypot.png` |
| `icon.tower.traffic-valve` | `ui/icons/tower-traffic-valve.png` |

### Bug type icons (next-wave preview)

Draw each bug by its most recognizable shape, so the four never look alike.

| id | File | What to draw |
|----|------|--------------|
| `icon.enemy.wormy` | `ui/icons/enemy-wormy.png` | The worm's smiling head and curled body |
| `icon.enemy.trojy` | `ui/icons/enemy-trojy.png` | The beetle's wooden-horse shell, seen from the side |
| `icon.enemy.phisher` | `ui/icons/enemy-phisher.png` | A leaf with a tiny fishing rod and hook poking out of it |
| `icon.enemy.buzz-cloud` | `ui/icons/enemy-buzz-cloud.png` | Three mosquitoes inside a small round cloud |

### Upgrade icons

Upgrades apply to any tuber, so draw the effect, not a specific tuber.

| id | File | What to draw |
|----|------|--------------|
| `icon.upgrade.extended-range` | `ui/icons/upgrade-extended-range.png` | A sprout with rings spreading out around it: the tuber reaches farther |
| `icon.upgrade.double-shot` | `ui/icons/upgrade-double-shot.png` | Two identical sprouts side by side: the tuber acts twice |

### HUD icons

| id | File | What to draw |
|----|------|--------------|
| `icon.hud.bits` | `ui/icons/hud-bits.png` | A seed engraved with a 1 or a 0 |
| `icon.hud.node-integrity` | `ui/icons/hud-node-integrity.png` | The server tree house with a leaf on its roof: how healthy the Central Node is |
| `icon.hud.wave` | `ui/icons/hud-wave.png` | Three small bug silhouettes in a row |
| `icon.hud.sell` | `ui/icons/hud-sell.png` | A tuber popping out of the ground with a seed beside it: sell it and get bits back |
| `icon.hud.target` | `ui/icons/hud-target.png` | A ring of leaves around a small bug (tower menu: change target strategy) |
| `icon.hud.call-wave` | `ui/icons/hud-call-wave.png` | A farm bell with a forward arrow (call the next wave early) |

### Level thumbnails (map select)

PNG 512x256, no transparency needed. One per level, shown on its card in map select. Each one shows the level's look from "Levels and their themes".

| id | File | What to draw |
|----|------|--------------|
| `icon.map.treehouse-grove` | `ui/maps/treehouse-grove.png` | The sunny garden at the foot of the server tree house, with the furrow winding between planting beds |
| `icon.map.root-cellar` | `ui/maps/root-cellar.png` | The dark cellar among the roots, lit by glowing mushrooms, with server racks wired into the roots |
| `icon.map.canopy-uplink` | `ui/maps/canopy-uplink.png` | The treetops: thick branches, leaves and antenna dishes against open sky |

---

## 3. Fonts — TTF

Rendered at runtime with gdx-freetype (any pixel size), so one TTF per role is enough. Deliver the two weights. The title font must include the accented characters of the game's name (for example `é`).

| id | File | Use |
|----|------|-----|
| `font.title` | `ui/fonts/title.ttf` | Screen titles, headings |
| `font.body` | `ui/fonts/body.ttf` | HUD numbers, labels, menu text |

Pick fonts whose license allows redistribution in a public open-source repo (e.g. SIL OFL). Note the source and license when you hand them over.

---

## 4. Audio

OGG Vorbis only. Music 44.1 kHz stereo; SFX mono. Keep SFX short (under ~1 s). Keep the mood warm and friendly; spraying a bug sounds like a soft puff, not a hit.

### Sound effects

| id | File | Trigger |
|----|------|---------|
| `sfx.tower.place` | `audio/sfx/tower-place.ogg` | Tuber planted |
| `sfx.tower.fire` | `audio/sfx/tower-fire.ogg` | Tuber acts |
| `sfx.tower.upgrade` | `audio/sfx/tower-upgrade.ogg` | Tuber upgraded |
| `sfx.tower.sell` | `audio/sfx/tower-sell.ogg` | Tuber sold: it pops out of the ground |
| `sfx.enemy.hit` | `audio/sfx/enemy-hit.ogg` | Bug sprayed |
| `sfx.enemy.disinfected` | `audio/sfx/enemy-disinfected.ogg` | Bug disinfected and leaves |
| `sfx.enemy.trojy-open` | `audio/sfx/enemy-trojy-open.ogg` | Trojy's shell opens |
| `sfx.enemy.phisher-reveal` | `audio/sfx/enemy-phisher-reveal.ogg` | Phisher's leaf disguise drops |
| `sfx.enemy.wormy-split` | `audio/sfx/enemy-wormy-split.ogg` | Wormy splits |
| `sfx.node.damaged` | `audio/sfx/node-damaged.ogg` | Central Node takes damage |
| `sfx.ui.click` | `audio/sfx/ui-click.ogg` | Button / menu click |
| `sfx.wave.start` | `audio/sfx/wave-start.ogg` | Wave begins |
| `sfx.wave.call` | `audio/sfx/wave-call.ogg` | Next wave called early (bonus bits) |
| `sfx.wave.cleared` | `audio/sfx/wave-cleared.ogg` | Wave cleared |

### Music (loopable tracks)

| id | File | Use |
|----|------|-----|
| `music.headquarters` | `audio/music/headquarters.ogg` | Menus / Headquarters |
| `music.defense` | `audio/music/defense.ogg` | During a match (fallback for every level) |
| `music.defense@<theme>` | `audio/music/<theme>.ogg` | Optional track per level theme |

---

## 5. UX mockups (Figma export)

The client screens follow your Figma mockups. Export them as PNG (or PDF) into `docs/ux/` so the layouts can be matched. One file per screen:

| Screen | File |
|--------|------|
| Headquarters | `docs/ux/headquarters.png` |
| Map select (three level cards: thumbnail, name, difficulty, waves) | `docs/ux/map-select.png` |
| Defense (in-match HUD, build spots visible, build time countdown, call wave button with its bonus) | `docs/ux/defense.png` |
| Build spot menu (open on a free spot: 4 tubers with cost, one locked) | `docs/ux/build-spot-menu.png` |
| Tower menu (open on a planted tuber: upgrades, target, sell) | `docs/ux/tower-menu.png` |
| Agent report | `docs/ux/agent-report.png` |
| Leaderboard | `docs/ux/leaderboard.png` |

---

## Folder layout

Everything lives under the `assets/` folder; the manifest paths are relative to it.

```
assets/
  manifest.json
  models/
    towers/     tower-*.glb
    enemies/    enemy-*.glb
    tiles/      tile-*.glb  (base set)
      <theme>/  tile-*.glb  (optional themed set per level)
    node/       node-central.glb
    agent/      agent-mascot.glb
    props/      prop-*.glb
  ui/
    icons/      *.png  (128x128, loaded one file per icon)
    maps/       *.png  (512x256 level thumbnails)
    fonts/      *.ttf
  audio/
    sfx/        *.ogg
    music/      *.ogg
docs/
  ux/           *.png  (Figma exports)
```

## Format summary

| Asset | Format | Key constraints |
|-------|--------|-----------------|
| Models | `.glb` (glTF 2.0 binary) | Y-up, 1 unit = 1 tile, +Z facing, textures embedded PNG, power-of-two |
| Icons | `.png` 128x128 | Transparent, distinct by shape (not color alone) |
| Fonts | `.ttf` | Redistributable license (e.g. OFL); title font covers accented characters |
| Audio | `.ogg` | Music 44.1 kHz stereo, SFX mono |
| Mockups | `.png` / `.pdf` | One per screen, into `docs/ux/` |

## Delivery priority

To unblock development fastest, deliver in this order. Placeholders cover anything not yet delivered.

1. **UX mockups** — needed to build the screens and the two in-match menus correctly.
2. **Base tiles + Central Node** — one set that works on every level, especially a planting-bed build spot that stands out from the farm ground. Then themed tiles and props, one level at a time, starting with Treehouse Grove.
3. **Tuber + bug models** — the core match view.
4. **Icons + fonts** — HUD and the build spot and tower menus.
5. **Audio** — polish, lowest priority.

There are no spy missions any more, so nothing is needed for them (no mission music, no mission mockup).
