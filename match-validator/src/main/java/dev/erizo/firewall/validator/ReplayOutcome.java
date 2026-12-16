package dev.erizo.firewall.validator;

import dev.erizo.firewall.defense.MatchResult;

/** How a replay ended: with a result, or stopped by an illegal command. */
record ReplayOutcome(MatchResult result, String illegalCommand) {

    static ReplayOutcome finished(MatchResult result) {
        return new ReplayOutcome(result, null);
    }

    static ReplayOutcome illegal(String reason) {
        return new ReplayOutcome(null, reason);
    }
}
