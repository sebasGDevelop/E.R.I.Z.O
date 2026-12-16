package dev.erizo.firewall.api.validation;

import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.RecordedCommand;
import java.util.List;

/** The match the API asks the match validator to replay. */
public record ValidationRequestDto(
        String mapId,
        long seed,
        String mode,
        String waveSetVersion,
        double scoreMultiplier,
        long clientScore,
        List<RecordedCommand> commands) {

    /** The request for a stored match. */
    public static ValidationRequestDto of(MatchRecord match, String waveSetVersion, double scoreMultiplier) {
        return new ValidationRequestDto(match.mapId(), match.seed().value(), match.mode().name(), waveSetVersion,
                scoreMultiplier, match.score(), match.commands());
    }
}
