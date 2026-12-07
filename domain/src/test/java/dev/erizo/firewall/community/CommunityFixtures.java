package dev.erizo.firewall.community;

import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.List;

final class CommunityFixtures {

    static final LocalDate TODAY = LocalDate.parse("2026-12-09");

    private CommunityFixtures() {
    }

    static MatchRecord match(MatchMode mode, LocalDate date, int nodeIntegrity, long score) {
        return match(mode, date, nodeIntegrity, score, MatchStatus.PENDING_VALIDATION);
    }

    static MatchRecord match(MatchMode mode, LocalDate date, int nodeIntegrity, long score, MatchStatus status) {
        int wavesCleared = nodeIntegrity > 0 ? 8 : 5;
        return new MatchRecord("match-" + date + "-" + score, "agent-1", "treehouse-grove", new Seed(42), mode, date,
                wavesCleared, nodeIntegrity, score, status, List.of());
    }
}
