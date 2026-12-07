package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.UnknownMatchException;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MatchLookupUseCaseTest {

    private final CommunityTestKit kit = new CommunityTestKit();

    private MatchRecord stored(MatchStatus status) {
        MatchRecord match = new MatchRecord("match-1", "agent-1", FakeContent.EASY_MAP, new Seed(42), MatchMode.STANDARD,
                LocalDate.parse("2026-12-09"), 8, 14, 5500, status, List.of());
        kit.matches.save(match, Optional.empty());
        return match;
    }

    @Test
    void find_storedMatch_isReturned() {
        MatchRecord match = stored(MatchStatus.PENDING_VALIDATION);

        assertThat(kit.getMatch.find("match-1")).isEqualTo(match);
    }

    @Test
    void find_unknownMatch_isRejected() {
        assertThatThrownBy(() -> kit.getMatch.find("match-9"))
                .isInstanceOf(UnknownMatchException.class)
                .hasMessage("Unknown match: match-9");
    }

    @Test
    void delete_draft_removesIt() {
        stored(MatchStatus.PENDING_VALIDATION);

        kit.deleteDraftMatch.delete("match-1");

        assertThat(kit.matches.findById("match-1")).isEmpty();
    }

    @Test
    void delete_validatedMatch_isRejected() {
        stored(MatchStatus.VALIDATED);

        assertThatThrownBy(() -> kit.deleteDraftMatch.delete("match-1")).isInstanceOf(MatchNotDraftException.class);
    }

    @Test
    void delete_unknownMatch_isRejected() {
        assertThatThrownBy(() -> kit.deleteDraftMatch.delete("match-9")).isInstanceOf(UnknownMatchException.class);
    }
}
