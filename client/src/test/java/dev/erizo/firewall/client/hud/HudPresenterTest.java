package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HudPresenterTest {

    private final RecordingHudView view = new RecordingHudView();
    private final HudPresenter presenter = new HudPresenter(view, 8);

    private static DefenseMatch freshMatch() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            rows.add(new ArrayList<>(Collections.nCopies(MapLayout.WIDTH, TileType.BUILD)));
        }
        List<GridPosition> steps = new ArrayList<>();
        for (int x = 0; x < MapLayout.WIDTH; x++) {
            rows.get(0).set(x, TileType.PATH);
            steps.add(new GridPosition(x, 0));
        }
        rows.get(0).set(0, TileType.SPAWN);
        rows.get(0).set(MapLayout.WIDTH - 1, TileType.NODE);
        MapLayout map = MapLayout.fromRows(rows);
        return DefenseMatch.start(map, EnemyPath.over(map, steps));
    }

    @Test
    void refresh_showsTheMatchBits() {
        presenter.refresh(freshMatch(), 1, 300, List.of(), Optional.empty());

        assertThat(view.lastStatus.bits()).isEqualTo(100);
    }

    @Test
    void refresh_showsTheNodeIntegrity() {
        presenter.refresh(freshMatch(), 1, 300, List.of(), Optional.empty());

        assertThat(view.lastStatus.nodeIntegrity()).isEqualTo(20);
    }

    @Test
    void refresh_showsTheTotalWaves() {
        presenter.refresh(freshMatch(), 2, 300, List.of(), Optional.empty());

        assertThat(view.lastStatus.waveLabel()).isEqualTo("Wave 2/8");
    }

    @Test
    void refresh_previewsEachEnemyTypeOnce() {
        presenter.refresh(freshMatch(), 1, 300,
                List.of(EnemyKind.WORMY, EnemyKind.WORMY, EnemyKind.TROJY, EnemyKind.WORMY), Optional.empty());

        assertThat(view.lastStatus.nextWaveEnemies()).containsExactly(EnemyKind.WORMY, EnemyKind.TROJY);
    }

    @Test
    void refresh_passesTheCallOfferThrough() {
        presenter.refresh(freshMatch(), 2, 0, List.of(), Optional.of(new CallOffer(3, 40)));

        assertThat(view.lastStatus.callOffer()).contains(new CallOffer(3, 40));
    }

    private static final class RecordingHudView implements HudView {

        private HudSnapshot lastStatus;

        @Override
        public void showStatus(HudSnapshot snapshot) {
            lastStatus = snapshot;
        }
    }
}

