package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.community.MatchRecord;
import java.time.LocalDate;

/** A submitted match as the API shows it. */
public record MatchDto(
        String id,
        String agentId,
        String mapId,
        long seed,
        String mode,
        LocalDate date,
        int wavesCleared,
        int nodeIntegrity,
        long score,
        String status) {

    /** The match's fields, without its commands. */
    public static MatchDto from(MatchRecord match) {
        return new MatchDto(match.id(), match.agentId(), match.mapId(), match.seed().value(), WireNames.of(match.mode()),
                match.date(), match.wavesCleared(), match.nodeIntegrity(), match.score(), WireNames.of(match.status()));
    }
}