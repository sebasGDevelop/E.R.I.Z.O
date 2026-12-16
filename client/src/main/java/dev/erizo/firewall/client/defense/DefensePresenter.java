package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.application.AdvanceTickUseCase;
import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.client.hud.CallOffer;
import dev.erizo.firewall.client.render.FixedStepLoop;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.CallWaveCommand;
import dev.erizo.firewall.defense.ChangeTargetCommand;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchCommand;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.MatchTicker;
import dev.erizo.firewall.defense.PlaceTowerCommand;
import dev.erizo.firewall.defense.SellTowerCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.defense.UpgradeTowerCommand;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Runs the live match for the defense screen: advances ticks and records the player's commands only
 * after the match confirms they are allowed, so they never fail on replay.
 */
public final class DefensePresenter {

    private final MatchTicker ticker;
    private final MapLayout map;
    private final CommandLog commandLog = new CommandLog();
    private final List<RecordedCommand> recorded = new ArrayList<>();
    private final AdvanceTickUseCase advanceTick;
    private final List<WaveDefinition> waves;
    private final FixedStepLoop loop = new FixedStepLoop();
    private final EnemyTracks tracks;
    private final Map<GridPosition, TargetStrategyKind> strategies = new HashMap<>();

    public DefensePresenter(
            StartMatchUseCase startMatch,
            EnemyPath path,
            List<WaveDefinition> waves,
            DomainEventPublisher events) {
        this.ticker = startMatch.start(commandLog, events);
        this.map = startMatch.layout();
        this.advanceTick = new AdvanceTickUseCase(ticker);
        this.waves = List.copyOf(waves);
        this.tracks = new EnemyTracks(path);
    }

    /** Advances the match by the frame time, unless the match is over. */
    public void update(float deltaSeconds) {
        if (!ticker.isOver()) {
            loop.advance(deltaSeconds, this::step);
        }
    }

    /** During the opening lesson only a recorded planting or upgrade advances a single tick. */
    public void applyPendingCommand() {
        if (hasCommandThisTick()) {
            step();
        }
    }

    private boolean canPlace(TowerKind kind, GridPosition tile) {
        return !hasCommandThisTick() && ticker.match().canPlaceTower(kind, tile);
    }

    /** Places a tower if allowed, returning whether the command was recorded. */
    public boolean placeTower(TowerKind kind, GridPosition tile) {
        return recordIf(canPlace(kind, tile), new PlaceTowerCommand(ticker.tick(), kind, tile),
                RecordedCommand.placeTower(ticker.tick(), kind, tile));
    }

    private boolean canUpgrade(GridPosition tile, UpgradeKind upgrade) {
        return !hasCommandThisTick() && ticker.match().canUpgradeTowerAt(tile, upgrade);
    }

    /** Upgrades the tower on the tile if allowed, returning whether the command was recorded. */
    public boolean upgrade(GridPosition tile, UpgradeKind upgrade) {
        return recordIf(canUpgrade(tile, upgrade), new UpgradeTowerCommand(ticker.tick(), tile, upgrade),
                RecordedCommand.upgradeTower(ticker.tick(), tile, upgrade));
    }

    /** Sells the tower on the tile if there is one, returning whether the command was recorded. */
    public boolean sell(GridPosition tile) {
        boolean recorded = recordIf(hasTowerAt(tile), new SellTowerCommand(ticker.tick(), tile),
                RecordedCommand.sellTower(ticker.tick(), tile));
        if (recorded) {
            strategies.remove(tile);
        }
        return recorded;
    }

    /** Switches the tower on the tile to the next targeting strategy, returning whether it was recorded. */
    public boolean cycleStrategy(GridPosition tile) {
        TargetStrategyKind next = nextStrategy(strategyAt(tile));
        boolean recorded = recordIf(hasTowerAt(tile), new ChangeTargetCommand(ticker.tick(), tile, next),
                RecordedCommand.changeTarget(ticker.tick(), tile, next));
        if (recorded) {
            strategies.put(tile, next);
        }
        return recorded;
    }

    /** The targeting strategy chosen for the tower on the tile; towers start on FIRST. */
    public TargetStrategyKind strategyAt(GridPosition tile) {
        return strategies.getOrDefault(tile, TargetStrategyKind.FIRST);
    }

    /** Calls the next wave early if the match allows it now, returning whether the command was recorded. */
    public boolean callWave() {
        boolean allowed = !hasCommandThisTick() && ticker.match().canCallWave(ticker.tick());
        return recordIf(allowed, new CallWaveCommand(ticker.tick()), RecordedCommand.callWave(ticker.tick()));
    }

    /** The call offer to show now: the wave a call would start and the bonus it would pay, when one can be called. */
    public Optional<CallOffer> callOffer() {
        int tick = ticker.tick();
        if (!ticker.match().canCallWave(tick)) {
            return Optional.empty();
        }
        return Optional.of(new CallOffer(ticker.match().nextCallableWaveNumber(tick), ticker.match().callBonus(tick)));
    }

    /** The menu for the clicked tile: towers to build on a free build spot, or the menu of the tower on it. */
    public Optional<SpotMenuModel> menuAt(GridPosition tile) {
        return SpotMenuModel.forTile(map, ticker.match(), tile, strategyAt(tile));
    }

    /** The enemy types of the wave the player builds for next. */
    public List<EnemyKind> nextWaveEnemies() {
        int upcoming = ticker.buildTicksRemaining() > 0 ? ticker.waveNumber() : ticker.waveNumber() + 1;
        return waves.stream()
                .filter(wave -> wave.number() == upcoming)
                .findFirst()
                .map(wave -> wave.groups().stream()
                        .map(group -> EnemyKind.fromContentId(group.enemyType()))
                        .distinct()
                        .toList())
                .orElse(List.of());
    }

    public boolean isOver() {
        return ticker.isOver();
    }

    public MatchResult result() {
        return ticker.result();
    }

    /** The commands the player issued so far, in the form a submitted match carries them. */
    public List<RecordedCommand> recordedCommands() {
        return List.copyOf(recorded);
    }

    public DefenseMatch match() {
        return ticker.match();
    }

    public EnemyTracks tracks() {
        return tracks;
    }

    /** How far the render is between the last tick and the next. */
    public double alpha() {
        return loop.alpha();
    }

    public int tick() {
        return ticker.tick();
    }

    public int waveNumber() {
        return ticker.waveNumber();
    }

    public int totalWaves() {
        return waves.size();
    }

    public int buildTicksRemaining() {
        return ticker.buildTicksRemaining();
    }

    private void step() {
        if (ticker.isOver()) {
            return;
        }
        advanceTick.advance();
        tracks.capture(ticker.match().activeEnemies());
    }

    private boolean recordIf(boolean allowed, MatchCommand command, RecordedCommand submitted) {
        if (allowed) {
            commandLog.record(command);
            recorded.add(submitted);
        }
        return allowed;
    }

    private boolean hasCommandThisTick() {
        return !commandLog.commandsAt(ticker.tick()).isEmpty();
    }

    private boolean hasTowerAt(GridPosition tile) {
        return !hasCommandThisTick() && ticker.match().towerAt(tile).isPresent();
    }

    private static TargetStrategyKind nextStrategy(TargetStrategyKind current) {
        TargetStrategyKind[] kinds = TargetStrategyKind.values();
        return kinds[(current.ordinal() + 1) % kinds.length];
    }
}
