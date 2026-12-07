package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRecord;

/** Withdraws a match that is still pending validation. */
public final class DeleteDraftMatchUseCase {

    private final GetMatchUseCase find;
    private final MatchRecordRepository matches;

    public DeleteDraftMatchUseCase(GetMatchUseCase find, MatchRecordRepository matches) {
        this.find = find;
        this.matches = matches;
    }

    /** Deletes the draft match, rejecting an unknown match and one already validated or rejected. */
    public void delete(String matchId) {
        MatchRecord match = find.find(matchId);
        if (!match.isDraft()) {
            throw new MatchNotDraftException("Only a match pending validation can be deleted");
        }
        matches.delete(match.id());
    }
}
