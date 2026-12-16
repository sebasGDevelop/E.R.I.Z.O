package dev.erizo.firewall.validator;

import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveSetVersion;
import dev.erizo.firewall.content.WaveSource;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.InvalidPlacementException;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.MatchReplay;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.NotEnoughBitsException;
import dev.erizo.firewall.defense.UpgradeLimitReachedException;
import dev.erizo.firewall.defense.WaveCallNotAllowedException;
import dev.erizo.firewall.shared.Seed;
import java.util.List;
import java.util.Optional;

/** Replays a submitted match on the level's own tiles, build spots and waves and compares the scores. */
public class ReplayService {

    /** The last tick a command may be scheduled for, so that no replay runs without end. */
    public static final int MAX_COMMAND_TICK = 100_000;

    private final MapSource maps;
    private final WaveSource waves;

    public ReplayService(MapSource maps, WaveSource waves) {
        this.maps = maps;
        this.waves = waves;
    }

    /** Confirms the match when the replay reaches the claimed score; rejects it otherwise. */
    public ValidationResult validate(ValidationRequest request) {
        Optional<MapDefinition> level = maps.maps().stream().filter(map -> map.id().equals(request.mapId())).findFirst();
        if (level.isEmpty()) {
            return ValidationResult.rejected(0, "Unknown map: " + request.mapId());
        }
        MapDefinition map = level.get();
        List<WaveDefinition> waveSet = waves.loadWaves(map.id());
        if (!WaveSetVersion.of(waveSet).equals(request.waveSetVersion())) {
            return ValidationResult.rejected(0, "The match was played on another version of the waves");
        }
        if (request.commands().stream().anyMatch(command -> command.tick() > MAX_COMMAND_TICK)) {
            return ValidationResult.rejected(0, "A command is scheduled after tick " + MAX_COMMAND_TICK);
        }
        return compare(replay(map, waveSet, request), request);
    }

    private ReplayOutcome replay(MapDefinition map, List<WaveDefinition> waveSet, ValidationRequest request) {
        CommandLog commandLog = new CommandLog();
        request.commands().stream().map(RecordedCommand::toMatchCommand).forEach(commandLog::record);
        MapTrace trace = MapTrace.of(map);
        try {
            MatchResult result = new MatchReplay(trace.layout(), trace.path(), waveSet)
                    .run(new Seed(request.seed()), commandLog, map.startingBits());
            return ReplayOutcome.finished(result);
        } catch (InvalidPlacementException | NotEnoughBitsException | UpgradeLimitReachedException
                | WaveCallNotAllowedException | IllegalArgumentException | IllegalStateException illegal) {
            return ReplayOutcome.illegal("Illegal command: " + illegal.getMessage());
        }
    }

    private static ValidationResult compare(ReplayOutcome outcome, ValidationRequest request) {
        if (outcome.illegalCommand() != null) {
            return ValidationResult.rejected(0, outcome.illegalCommand());
        }
        long serverScore = (long) Math.floor(outcome.result().score() * request.scoreMultiplier());
        if (serverScore != request.clientScore()) {
            return ValidationResult.rejected(serverScore,
                    "The replay scored " + serverScore + ", not the claimed " + request.clientScore());
        }
        return ValidationResult.confirmed(serverScore);
    }
}
