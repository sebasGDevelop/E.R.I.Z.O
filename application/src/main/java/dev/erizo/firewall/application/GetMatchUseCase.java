package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.UnknownMatchException;

/** Reads a submitted match. */
public final class GetMatchUseCase {

    private final MatchRecordRepository matches;

    public GetMatchUseCase(MatchRecordRepository matches) {
        this.matches = matches;
    }

    /** The match with the given id, rejecting an unknown id. */
    public MatchRecord find(String matchId) {
        return matches.findById(matchId).orElseThrow(() -> new UnknownMatchException("Unknown match: " + matchId));
    }
}
