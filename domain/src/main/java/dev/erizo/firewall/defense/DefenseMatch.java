package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.TowerId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The running match: map, path, economy, node integrity, placed towers and the wave schedule. */
public final class DefenseMatch {

    private final MapLayout map;
    private final EnemyPath path;
    private final List<Tower> towers;
    private final List<Enemy> enemies;
    private final DomainEventPublisher events;
    private final WaveSchedule schedule;
    private final EnemyFactory enemyFactory;
    private Bits bits;
    private NodeIntegrity nodeIntegrity;
    private long nextTowerId;
    private int towersSold;

    private boolean lost;

    private DefenseMatch(
            MapLayout map,
            EnemyPath path,
            List<WaveDefinition> waves,
            int startingBits,
            DomainEventPublisher events) {
        this.map = map;
        this.path = path;
        this.events = events;
        this.schedule = new WaveSchedule(List.copyOf(waves), new WaveBuilder());
        this.enemyFactory = new EnemyFactory();
        this.towers = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.bits = new Bits(startingBits);
        this.nodeIntegrity = NodeIntegrity.full();
        this.nextTowerId = 1;
        this.towersSold = 0;
        this.lost = false;
    }

    /** Starts a wave-less match that publishes its events nowhere, for setup and unit tests. */
    public static DefenseMatch start(MapLayout map, EnemyPath path) {
        return start(map, path, new DomainEventPublisher());
    }

    /** Starts a wave-less match that publishes its events through the given publisher. */
    public static DefenseMatch start(MapLayout map, EnemyPath path, DomainEventPublisher events) {
        return new DefenseMatch(map, path, List.of(), Bits.STARTING_AMOUNT, events);
    }

    /** Starts a full match with its waves and starting bits, publishing through the given publisher. */
    public static DefenseMatch start(
            MapLayout map,
            EnemyPath path,
            List<WaveDefinition> waves,
            int startingBits,
            DomainEventPublisher events) {
        return new DefenseMatch(map, path, waves, startingBits, events);
    }

    /** Spawns whatever the wave now arriving releases at this tick. */
    public void spawnDueEnemies(int tick) {
        schedule.spawnDue(this, enemyFactory, tick);
    }

    /** Moves the wave schedule on at this tick: next-wave progress and per-wave clearing. */
    public void advanceWaves(int tick) {
        schedule.advance(this, tick);
    }

    /** Calls the next wave at the tick, paying its bonus and publishing a {@link WaveCalled} event. */
    public void callWave(int tick) {
        int calledNumber = schedule.nextCallableWaveNumber(tick);
        int bonus = schedule.callNext(tick);
        bits = bits.add(bonus);
        events.publish(new WaveCalled(calledNumber, bonus));
    }

    /** Whether a wave can be called now. */
    public boolean canCallWave(int tick) {
        return schedule.canCallNext(tick);
    }

    /** The number of the wave a call would start now, or zero when none can. */
    public int nextCallableWaveNumber(int tick) {
        return schedule.nextCallableWaveNumber(tick);
    }

    /** The bonus bits a call would pay now. */
    public int callBonus(int tick) {
        return schedule.callBonus(tick);
    }

    /** The number of the wave being fought or built for. */
    public int currentWaveNumber() {
        return schedule.currentWaveNumber();
    }

    /** The build ticks left before the wave now arriving starts. */
    public int buildTicksRemaining(int tick) {
        return schedule.buildTicksRemaining(tick);
    }

    public int wavesCleared() {
        return schedule.wavesCleared();
    }

    public boolean allWavesCleared() {
        return schedule.allWavesCleared();
    }

    /** Places a tower of the given kind, rejecting an illegal tile or insufficient bits. */
    public Tower placeTower(TowerKind kind, GridPosition position) {
        requireBuildableTile(position);
        requireFreeTile(position);
        bits = bits.spend(kind.cost());
        Tower tower = new Tower(new TowerId(nextTowerId++), kind, position, events);
        towers.add(tower);
        events.publish(new TowerPlaced(tower.id(), kind, position));
        return tower;
    }

    /** Whether a tower of the kind could be placed on the tile now: a free BUILD tile the player can afford. */
    public boolean canPlaceTower(TowerKind kind, GridPosition position) {
        return map.contains(position)
                && map.tileAt(position) == TileType.BUILD
                && towerAt(position).isEmpty()
                && bits.canAfford(kind.cost());
    }

    /** Whether the tower on the tile could take the upgrade now: below the upgrade limit and affordable. */
    public boolean canUpgradeTowerAt(GridPosition position, UpgradeKind upgrade) {
        return towerAt(position).filter(tower -> tower.upgradeCount() < Tower.MAX_UPGRADES).isPresent()
                && bits.canAfford(upgrade.cost());
    }

    /** Adds an enemy to the field, as a wave spawns or a test sets up. */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    /** Changes a placed tower's targeting strategy. */
    public void changeTarget(Tower tower, TargetStrategy strategy) {
        tower.retargetWith(strategy);
    }

    /** Upgrades a tower, rejecting it when the limit is reached or bits are short. */
    public void upgradeTower(Tower tower, UpgradeKind upgrade) {
        tower.requireUpgradeAllowed();
        bits = bits.spend(upgrade.cost());
        tower.upgradeWith(upgrade);
    }

    /** Sells a tower, removing it and refunding 70% of the bits spent on it. */
    public void sellTower(Tower tower) {
        if (!towers.remove(tower)) {
            throw new InvalidPlacementException("Tower is not on the field");
        }
        bits = bits.add(tower.sellRefund());
        towersSold++;
    }

    /** Upgrades the tower on the given tile, rejecting an empty tile. */
    public void upgradeTowerAt(GridPosition position, UpgradeKind upgrade) {
        upgradeTower(requireTowerAt(position), upgrade);
    }

    /** Sells the tower on the given tile, rejecting an empty tile. */
    public void sellTowerAt(GridPosition position) {
        sellTower(requireTowerAt(position));
    }

    /** Retargets the tower on the given tile, rejecting an empty tile. */
    public void changeTargetAt(GridPosition position, TargetStrategyKind strategyKind) {
        requireTowerAt(position).retargetWith(strategyKind.create());
    }

    /** Runs every tower's per-tick action against the enemies within its range. */
    public void tickTowers() {
        for (Tower tower : towers) {
            tower.act(enemiesInRangeOf(tower), path);
        }
    }

    /** Moves every active enemy one tick, banking bounties and leaks at the node. */
    public void advanceEnemies() {
        List<Enemy> released = new ArrayList<>();
        for (Enemy enemy : enemies) {
            advanceEnemy(enemy);
            released.addAll(releasedBy(enemy));
        }
        enemies.addAll(released);
    }

    /** Adds a disinfected enemy's bounty to the player's bits. */
    public void rewardDisinfect(Enemy enemy) {
        bits = bits.add(enemy.bounty());
    }

    /** Publishes a match event to the registered listeners. */
    public void publish(DomainEvent event) {
        events.publish(event);
    }

    public boolean isLost() {
        return lost;
    }

    public int towersSold() {
        return towersSold;
    }

    public List<Enemy> enemies() {
        return List.copyOf(enemies);
    }

    public List<Enemy> activeEnemies() {
        return enemies.stream().filter(enemy -> !enemy.isResolved()).toList();
    }

    /** Whether the given wave has released at least one enemy that is still on the field. */
    public boolean hasActiveEnemiesOfWave(int waveNumber) {
        return enemies.stream()
                .filter(enemy -> !enemy.isResolved())
                .anyMatch(enemy -> enemy.waveNumber() == waveNumber);
    }

    public Optional<Tower> towerAt(GridPosition position) {
        return towers.stream().filter(tower -> tower.position().equals(position)).findFirst();
    }

    public List<Tower> towers() {
        return List.copyOf(towers);
    }

    public Bits bits() {
        return bits;
    }

    public NodeIntegrity nodeIntegrity() {
        return nodeIntegrity;
    }

    private void requireBuildableTile(GridPosition position) {
        if (!map.contains(position) || map.tileAt(position) != TileType.BUILD) {
            throw new InvalidPlacementException("Tile " + position + " is not a build spot");
        }
    }

    private void requireFreeTile(GridPosition position) {
        if (towerAt(position).isPresent()) {
            throw new InvalidPlacementException("Tile " + position + " is already occupied");
        }
    }

    private List<Enemy> enemiesInRangeOf(Tower tower) {
        return enemies.stream()
                .filter(enemy -> !enemy.isResolved())
                .filter(enemy -> tower.covers(enemy, path))
                .toList();
    }

    private void advanceEnemy(Enemy enemy) {
        if (enemy.isResolved()) {
            return;
        }
        if (enemy.isDisinfected()) {
            rewardDisinfect(enemy);
            enemy.markResolved();
            events.publish(new EnemyDisinfected(enemy.id(), enemy.bounty()));
            return;
        }
        enemy.advance();
        if (enemy.hasReachedNode(path)) {
            leakAt(enemy);
        }
    }

    private List<Enemy> releasedBy(Enemy enemy) {
        Optional<SpawnTrigger> due = dueTrigger(enemy);
        List<Enemy> cargo = due.map(trigger -> cargoOf(enemy, trigger)).orElse(List.of());
        due.filter(SpawnTrigger::removesSource).ifPresent(trigger -> enemy.markResolved());
        return cargo;
    }

    private Optional<SpawnTrigger> dueTrigger(Enemy enemy) {
        return enemy.kind().spawnTrigger()
                .filter(trigger -> !enemy.isResolved() && trigger.holdsFor(enemy, path));
    }

    private List<Enemy> cargoOf(Enemy source, SpawnTrigger trigger) {
        return trigger.releasedFrom(source).stream()
                .map(kind -> enemyFactory.releaseFrom(source, kind))
                .toList();
    }

    private void leakAt(Enemy enemy) {
        nodeIntegrity = nodeIntegrity.subtract(enemy.leak());
        enemy.markResolved();
        events.publish(new NodeDamaged(enemy.leak(), nodeIntegrity.value()));
        if (nodeIntegrity.isBreached()) {
            lost = true;
        }
    }

    private Tower requireTowerAt(GridPosition position) {
        return towerAt(position)
                .orElseThrow(() -> new InvalidPlacementException("No tower on tile " + position));
    }
}
