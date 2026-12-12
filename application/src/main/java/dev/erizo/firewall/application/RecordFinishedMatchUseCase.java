package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.shared.Seed;
import java.util.List;
import java.util.Optional;

/** Sends a finished standard match, with the commands that produced it, to where the agent's matches are kept. */
public final class RecordFinishedMatchUseCase {

    /** Standard matches draw no randomness, so they all replay from the same seed. */
    public static final Seed STANDARD_SEED = new Seed(0);

    private final MatchRepository matches;

    public RecordFinishedMatchUseCase(MatchRepository matches) {
        this.matches = matches;
    }

    /** Records the match once per idempotency key and returns it as stored. */
    public MatchRecord record(String agentId, String mapId, MatchResult result, List<RecordedCommand> commands,
            String idempotencyKey) {
        MatchSubmission submission = new MatchSubmission(agentId, mapId, STANDARD_SEED, MatchMode.STANDARD,
                result.wavesCleared(), result.nodeIntegrity(), result.score(), commands);
        return matches.submit(submission, Optional.of(idempotencyKey));
    }
}
