package dev.erizo.firewall.client.assets;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MissingAssetLogTest {

    private final List<String> warnings = new ArrayList<>();
    private final MissingAssetLog log = new MissingAssetLog(warnings::add);

    @Test
    void reportMissing_firstTime_emitsOneWarning() {
        log.reportMissing(AssetKind.MODEL, "tower.spike-wall");

        assertThat(warnings).hasSize(1);
    }

    @Test
    void reportMissing_sameIdTwice_emitsOnlyOneWarning() {
        log.reportMissing(AssetKind.MODEL, "tower.spike-wall");
        log.reportMissing(AssetKind.MODEL, "tower.spike-wall");

        assertThat(warnings).hasSize(1);
    }

    @Test
    void reportMissing_differentIds_emitsOneWarningEach() {
        log.reportMissing(AssetKind.MODEL, "tower.spike-wall");
        log.reportMissing(AssetKind.MODEL, "enemy.wormy");

        assertThat(warnings).hasSize(2);
    }

    @Test
    void reportMissing_namesTheMissingId() {
        log.reportMissing(AssetKind.MODEL, "tower.spike-wall");

        assertThat(warnings.get(0)).contains("tower.spike-wall");
    }
}
