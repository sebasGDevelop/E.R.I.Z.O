package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.application.AdvanceTickUseCase;
import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.client.mission.MissionOffer;
import dev.erizo.firewall.client.render.FixedStepLoop;
import dev.erizo.firewall.client.render.TowerSelection;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.ChangeTargetCommand;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MatchCommand;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.MatchTicker;
import dev.erizo.firewall.defense.PlaceTowerCommand;
import dev.erizo.firewall.defense.SellTowerCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.defense.UpgradeTowerCommand;
import dev.erizo.firewall.missions.AnswerMissionCommand;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.shared.GridPosition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Runs the live match for the defense screen: advances ticks, pauses for spy missions and records the
 * player's commands only after the match confirms they are allowed, so they never fail on replay.
 */
public final class DefensePresenter {

    private final MatchTicker ticker;
    private final CommandLog commandLog = new CommandLog();
    private final AdvanceTickUseCase advanceTick;
    private final MissionOffer missionOffer;
    private final List<WaveDefinition> waves;
    private final FixedStepLoop loop = new FixedStepLoop();
    private final EnemyTracks tracks;
    private final Map<GridPosition, TargetStrategyKind> strategies = new HashMap<>();
    private Mission pendingMission;

    public DefensePresenter(
            StartMatchUseCase startMatch,
            EnemyPath path,
            List<WaveDefinition> waves,
            MissionOffer missionOffer,
            DomainEventPublisher events) {
        events.register(missionOffer);
        this.ticker = startMatch.start(commandLog, events);
        this.advanceTick = new AdvanceTickUseCase(ticker);
        this.missionOffer = missionOffer;
        this.waves = List.copyOf(waves);
        this.tracks = new EnemyTracks(path);
    }

    /** Advances the match by the frame time, unless a spy mission is open or the match is over. */
    public void update(float deltaSeconds) {
        if (!isPaused() && !ticker.isOver()) {
            loop.advance(deltaSeconds, this::step);
        }
    }

    /** Whether a spy mission is open, which pauses the match and its build time. */
    public boolean isPaused() {
        return pendingMission != null;
    }

    public Optional<Mission> pendingMission() {
        return Optional.ofNullable(pendingMission);
    }

    /** Records the player's answer to the open mission; the match applies it on the next tick. */
    public void answerMission(int chosenOption) {
        if (pendingMission != null) {
            commandLog.record(new AnswerMissionCommand(ticker.tick(), pendingMission, chosenOption));
        }
    }

    /** Closes the open mission and lets the match run again. */
    public void resume() {
        pendingMission = null;
    }

    /** Whether a tower of the kind could be placed on the tile now. */
    public boolean canPlace(TowerKind kind, GridPosition tile) {
        return !hasCommandThisTick() && ticker.match().canPlaceTower(kind, tile);
    }

    /** Places a tower if allowed, returning whether the command was recorded. */
    public boolean placeTower(TowerKind kind, GridPosition tile) {
        return recordIf(canPlace(kind, tile), new PlaceTowerCommand(ticker.tick(), kind, tile));
    }

    /** Whether the tower on the tile could take the upgrade now. */
    public boolean canUpgrade(GridPosition tile, UpgradeKind upgrade) {
        return !hasCommandThisTick() && ticker.match().canUpgradeTowerAt(tile, upgrade);
    }

    /** Upgrades the tower on the tile if allowed, returning whether the command was recorded. */
    public boolean upgrade(GridPosition tile, UpgradeKind upgrade) {
        return recordIf(canUpgrade(tile, upgrade), new UpgradeTowerCommand(ticker.tick(), tile, upgrade));
    }

    /** Sells the tower on the tile if there is one, returning whether the command was recorded. */
    public boolean sell(GridPosition tile) {
        boolean recorded = recordIf(hasTowerAt(tile), new SellTowerCommand(ticker.tick(), tile));
        if (recorded) {
            strategies.remove(tile);
        }
        return recorded;
    }

    /** Switches the tower on the tile to the next targeting strategy, returning whether it was recorded. */
    public boolean cycleStrategy(GridPosition tile) {
        TargetStrategyKind next = nextStrategy(strategyAt(tile));
        boolean recorded = recordIf(hasTowerAt(tile), new ChangeTargetCommand(ticker.tick(), tile, next));
        if (recorded) {
            strategies.put(tile, next);
        }
        return recorded;
    }

    /** The targeting strategy chosen for the tower on the tile; towers start on FIRST. */
    public TargetStrategyKind strategyAt(GridPosition tile) {
        return strategies.getOrDefault(tile, TargetStrategyKind.FIRST);
    }

    /** What the selection panel shows for the tower on the tile, if there is one. */
    public Optional<TowerSelection> selectionAt(GridPosition tile) {
        return ticker.match().towerAt(tile).map(TowerSelection::of);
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
        if (isPaused() || ticker.isOver()) {
            return;
        }
        advanceTick.advance();
        tracks.capture(ticker.match().activeEnemies());
        missionOffer.take().ifPresent(mission -> pendingMission = mission);
    }

    private boolean recordIf(boolean allowed, MatchCommand command) {
        if (allowed) {
            commandLog.record(command);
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
