package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.defense.TowerKind;
import org.junit.jupiter.api.Test;

class GetContentUseCaseTest {

    private final GetContentUseCase content = new CommunityTestKit().contentQueries;

    @Test
    void levels_listsEasiestFirst() {
        assertThat(content.levels(PageQuery.first()).content()).extracting(LevelSummary::id)
                .containsExactly(FakeContent.EASY_MAP, FakeContent.MEDIUM_MAP);
    }

    @Test
    void levels_carryTheirWaveCount() {
        assertThat(content.levels(PageQuery.first()).content().get(0).waveCount()).isEqualTo(FakeContent.WAVES);
    }

    @Test
    void waves_pageOfALevel_holdsThatManyWaves() {
        assertThat(content.waves(FakeContent.EASY_MAP, new PageQuery(0, 5)).content()).hasSize(5);
    }

    @Test
    void waves_unknownLevel_isRejected() {
        assertThatThrownBy(() -> content.waves("sunflower-field", PageQuery.first()))
                .isInstanceOf(UnknownMapException.class);
    }

    @Test
    void map_unknownLevel_isRejected() {
        assertThatThrownBy(() -> content.map("sunflower-field")).isInstanceOf(UnknownMapException.class);
    }

    @Test
    void towers_listsEveryTower() {
        assertThat(content.towers(PageQuery.first()).content()).containsExactly(TowerKind.values());
    }
}
