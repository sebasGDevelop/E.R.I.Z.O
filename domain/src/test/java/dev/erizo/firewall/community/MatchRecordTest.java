package dev.erizo.firewall.community;

import static dev.erizo.firewall.community.CommunityFixtures.TODAY;
import static dev.erizo.firewall.community.CommunityFixtures.match;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MatchRecordTest {

    @Test
    void won_nodeStillStanding_isAWin() {
        assertThat(match(MatchMode.STANDARD, TODAY, 1, 4000).won()).isTrue();
    }

    @Test
    void won_nodeFell_isALoss() {
        assertThat(match(MatchMode.STANDARD, TODAY, 0, 2500).won()).isFalse();
    }

    @Test
    void isDraft_pendingValidation_isADraft() {
        assertThat(match(MatchMode.STANDARD, TODAY, 1, 4000).isDraft()).isTrue();
    }

    @Test
    void isDraft_validated_isNotADraft() {
        assertThat(match(MatchMode.STANDARD, TODAY, 1, 4000, MatchStatus.VALIDATED).isDraft()).isFalse();
    }

    @Test
    void new_integrityAboveTheStartingValue_isRejected() {
        assertThatThrownBy(() -> match(MatchMode.STANDARD, TODAY, 21, 4000)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_negativeScore_isRejected() {
        assertThatThrownBy(() -> match(MatchMode.STANDARD, TODAY, 5, -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
