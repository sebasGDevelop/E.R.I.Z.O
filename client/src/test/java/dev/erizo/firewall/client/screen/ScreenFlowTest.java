package dev.erizo.firewall.client.screen;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScreenFlowTest {

    private final List<ScreenId> shown = new ArrayList<>();
    private final ScreenFlow flow = new ScreenFlow(shown::add);

    @Test
    void replayAndAbandon_neverPassThroughTheResultScreen() {
        flow.openCampaign();
        flow.advance();
        flow.replay();
        flow.openCampaign();
        assertThat(shown).containsExactly(ScreenId.MAP_SELECT, ScreenId.DEFENSE, ScreenId.DEFENSE, ScreenId.MAP_SELECT);
    }

    @Test
    void current_atStart_isHeadquarters() {
        assertThat(flow.current()).isEqualTo(ScreenId.HEADQUARTERS);
    }

    @Test
    void advance_fromHeadquarters_goesToMapSelect() {
        flow.advance();

        assertThat(flow.current()).isEqualTo(ScreenId.MAP_SELECT);
    }

    @Test
    void advance_throughTheWholeFlow_visitsEveryScreenInOrder() {
        for (int step = 0; step < 5; step++) {
            flow.advance();
        }

        assertThat(shown).containsExactly(
                ScreenId.MAP_SELECT,
                ScreenId.DEFENSE,
                ScreenId.AGENT_REPORT,
                ScreenId.LEADERBOARD,
                ScreenId.HEADQUARTERS);
    }

    @Test
    void returnToHeadquarters_fromDefense_showsHeadquarters() {
        flow.advance();
        flow.advance();

        flow.returnToHeadquarters();

        assertThat(flow.current()).isEqualTo(ScreenId.HEADQUARTERS);
    }

    @Test
    void returnToHeadquarters_announcesTheChange() {
        flow.returnToHeadquarters();

        assertThat(shown).containsExactly(ScreenId.HEADQUARTERS);
    }
}
