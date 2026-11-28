package dev.erizo.firewall.application;

import dev.erizo.firewall.defense.MatchTicker;

/** Advances a live match by one tick, as the client's fixed-step loop calls it ten times a second. */
public final class AdvanceTickUseCase {

    private final MatchTicker ticker;

    public AdvanceTickUseCase(MatchTicker ticker) {
        this.ticker = ticker;
    }

    /** Runs one tick unless the match is over, returning whether the match is still running. */
    public boolean advance() {
        if (ticker.isOver()) {
            return false;
        }
        ticker.advance();
        return !ticker.isOver();
    }
}
