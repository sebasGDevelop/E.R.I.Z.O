package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class CampaignDifficultyTest {
    @Test
    void classicPreservesTheRankedInputsAndChallengesTightenEachLevel() {
        var source = new JsonContentSource();
        for (var map : source.maps()) {
            var waves = source.loadWaves(map.id());
            var hard = CampaignDifficulty.HARD.prepare(waves);
            var expert = CampaignDifficulty.EXPERT.prepare(waves);
            assertThat(CampaignDifficulty.CLASSIC.prepare(map)).isEqualTo(map);
            assertThat(CampaignDifficulty.CLASSIC.prepare(waves)).isEqualTo(source.loadWaves(map.id()));
            assertThat(CampaignDifficulty.HARD.prepare(map).startingBits()).isLessThan(map.startingBits());
            assertThat(CampaignDifficulty.EXPERT.prepare(map).startingBits())
                    .isBetween(70, CampaignDifficulty.HARD.prepare(map).startingBits() - 1);
            assertThat(expert).hasSameSizeAs(waves);
            assertThat(hard).hasSameSizeAs(waves);
            assertThat(count(hard)).isGreaterThan(count(waves));
            assertThat(count(expert)).isGreaterThan(count(hard));
            assertThat(expert.getFirst().groups().getFirst().intervalTicks())
                    .isLessThan(hard.getFirst().groups().getFirst().intervalTicks());
        }
    }

    private int count(List<WaveDefinition> waves) {
        return waves.stream().flatMap(wave -> wave.groups().stream()).mapToInt(WaveGroupDefinition::count).sum();
    }
}
