package dev.erizo.firewall.validator;

import dev.erizo.firewall.community.RecordedCommand;
import java.util.List;

/** A match to replay: its level, seed, mode, wave set version, score multiplier, claimed score and commands. */
public record ValidationRequest(
        String mapId,
        long seed,
        String mode,
        String waveSetVersion,
        double scoreMultiplier,
        long clientScore,
        List<RecordedCommand> commands) {

    public ValidationRequest {
        commands = commands == null ? List.of() : List.copyOf(commands);
    }
}
