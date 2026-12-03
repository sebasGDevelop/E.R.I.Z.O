# Product Roadmap

Tubérculos vs Plagas is a 3D isometric tower defense. E.R.I.Z.O. agents run a server
farm that is a real farm and defend the Central Node from waves of friendly bugs by
planting and upgrading tubers fitted with gadgets on the build spots each level
provides. It is pure play: between waves you build, there are no quizzes or question
breaks.

This roadmap holds the product backlog (epics and user stories) and the story
map (backbone, releases and estimates).

## Story Map

### Backbone (the main user journey, left to right)

Open headquarters -> Pick a level -> Build towers on build spots -> Survive waves
(call them early when ready) -> See report -> Check the level's ranking

### Releases

- **Release 1** — a short campaign of three levels (easy, medium, hard), each with
  its own path, build spots and look: build towers on fixed build spots, upgrade,
  retarget and sell them, survive 8 waves per level, call waves early for bonus
  bits, daily challenge, per-level leaderboards and profile.
- **Release 2** — more content and depth: more levels, level unlocks and star
  ratings, levels with two entrances, new towers and enemies, richer reports.
- **Release 3** — social and long-term play: groups, seasons, cosmetics and
  accessibility options.

Release 1 stories carry Fibonacci story points. Release 2 and Release 3 stories
are listed as scope only and are estimated when they are pulled into a release.

---

## Epics

### Epic: Defense

The level, its path and build spots, towers, upgrades, targeting, enemies, waves
and the match itself.

#### Release 1

**Build towers on build spots (5 pts)**
As an agent, I want each level to show where towers go and let me pick one from a menu, so that I can plan my defense.
- Given a free build spot and 50 bits, When I open its menu and pick a Spike Wall costing 40, Then the tower appears on that spot and my bits drop to 10.
- Given 30 bits, When I open a build spot menu, Then towers I cannot afford are shown locked and cannot be picked.
- Given a tile that is not a build spot, When I click it, Then no tower menu opens.

**Survive waves (8 pts)**
As an agent, I want enemies to arrive in waves along the path, with build time before each wave, so that the defense has a goal and I have time to prepare.
- Given a match starts, When the level opens, Then I get build time before wave 1 arrives.
- Given a wave is running, When an enemy reaches the Central Node, Then node integrity decreases.
- Given all 8 waves are cleared and integrity is above 0, When the last enemy is disinfected, Then the match ends in victory.

**Call the next wave early (3 pts)**
As an agent, I want to bring the next wave sooner when I am ready, so that I earn bonus bits and keep the pace up.
- Given 20 seconds of build time are left, When I call the next wave, Then it starts right away and I earn 40 bonus bits.
- Given enemies of the current wave are still on the level, When I call the next wave, Then both waves run together and I earn 60 bonus bits.
- Given wave 8 is the last wave, When it has started, Then there is nothing left to call.

**Three levels (5 pts)**
As an agent, I want three levels of rising difficulty, so that the game keeps challenging me.
- Given I open map select, When the levels load, Then I see Treehouse Grove, Root Cellar and Canopy Uplink in difficulty order, all playable.
- Given a level, When its defense is built well, Then all 8 waves can be cleared; When nothing is built, Then the Central Node falls.

**Upgrade, retarget and sell towers (3 pts)**
As an agent, I want to open a built tower's menu to upgrade, retarget or sell it, so that I can adapt my strategy.
- Given I have enough bits, When I upgrade a tower, Then its stats improve and bits are spent.
- Given a placed tower, When I sell it, Then I get part of its cost back and the build spot is free again.

#### Release 2

- As an agent, I want more levels, unlocked one after another with star ratings, so that I have a campaign to progress through.
- As an agent, I want levels with two entrances, so that I must split my defense.
- As an agent, I want new towers and enemy types, so that I face fresh tactical choices.

#### Release 3

- As an agent, I want seasonal defense modifiers, so that the meta changes over time.

### Epic: Content

Levels (tiles, path, build spots) and waves served by the API, so content grows
without code changes.

#### Release 1

**Load content from the API (3 pts)**
As an agent, I want levels and waves delivered as data, so that new content appears without updating the client.
- Given the API serves the Release 1 level and wave set, When I start a match, Then the level and its 8 waves load from that data.
- Given the API is unreachable, When I start a match, Then the bundled level and waves are used.

#### Release 2

- As a content author, I want to add a level as a data file with its build spots, so that I can expand the game without code changes.

#### Release 3

- As a content author, I want to version content sets, so that older clients keep working.

### Epic: Daily Challenge

A daily challenge with the same seed and wave modifier for everyone.

#### Release 1

**Daily challenge (5 pts)**
As an agent, I want a daily challenge with a fixed seed, so that I can compare results with others.
- Given two agents play the same day, When both start the challenge, Then they get the same seed and modifier.
- Given I finish today's challenge, When I open it again, Then my best score is shown.

#### Release 2

- As an agent, I want a history of past daily challenges, so that I can see how I improved.

#### Release 3

- As an agent, I want weekly themed challenges, so that there is variety beyond the daily run.

### Epic: Leaderboards

Weekly and group rankings, one level at a time.

#### Release 1

**Leaderboards (5 pts)**
As an agent, I want to see weekly and group rankings for a level, so that I can compete.
- Given scores exist, When I open the weekly ranking, Then I see the top agents ordered by score.
- Given I belong to a group, When I open its ranking, Then I only see members of that group.
- Given built-in training agents are listed, When I read the ranking, Then each of them is tagged as a training agent.

#### Release 2

- As an agent, I want all-time rankings, so that I can see the best scores ever.

#### Release 3

- As an agent, I want seasonal leaderboards that reset, so that newcomers can still compete.

### Epic: Profile

Agent profile with active playtime and achievements.

#### Release 1

**Profile and achievements (3 pts)**
As an agent, I want a profile with active playtime and achievements, so that I can see my progress.
- Given I played 30 active minutes, When I open my profile, Then it shows 30 minutes.
- Given I meet an achievement condition, When the match ends, Then the achievement is unlocked.

#### Release 2

- As an agent, I want achievement progress bars, so that I can see how close I am to the next one.

#### Release 3

- As an agent, I want profile cosmetics I can unlock, so that I can personalize my agent.
