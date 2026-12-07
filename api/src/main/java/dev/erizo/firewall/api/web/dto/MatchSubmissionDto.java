package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.RequestFields;
import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.shared.Seed;
import java.util.List;

/** The body of a request to submit a finished match. */
public record MatchSubmissionDto(
        String agentId,
        String mapId,
        Long seed,
        String mode,
        Integer wavesCleared,
        Integer nodeIntegrity,
        Long clientScore,
        List<CommandDto> commands) {

    /** The submission as the use case takes it, rejecting missing or unknown fields. */
    public MatchSubmission toSubmission() {
        return new MatchSubmission(
                agentId,
                mapId,
                new Seed(RequestFields.required(seed, "seed")),
                WireNames.parse(MatchMode.class, mode, "mode"),
                RequestFields.required(wavesCleared, "wavesCleared"),
                RequestFields.required(nodeIntegrity, "nodeIntegrity"),
                RequestFields.required(clientScore, "clientScore"),
                RequestFields.required(commands, "commands").stream().map(CommandDto::toCommand).toList());
    }
}
