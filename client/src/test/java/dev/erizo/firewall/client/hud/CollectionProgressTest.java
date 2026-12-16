package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences;
import com.badlogic.gdx.files.FileHandle;
import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CollectionProgressTest {

    @TempDir Path temp;
    private final List<WaveDefinition> waves = List.of(
            new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))));
    private final StartMatchUseCase start = new StartMatchUseCase(new JsonContentSource().map("treehouse-grove"), waves);

    private CollectionProgress load(String profile) {
        return new CollectionProgress(new Lwjgl3Preferences(new FileHandle(temp.resolve(profile).toFile())));
    }

    @Test
    void tutorial_canBeSkippedAndReplayedWithoutAffectingDiscoveries() {
        CollectionProgress first = load("first");
        assertThat(first.tutorialPending()).isTrue();
        first.setTutorialSeen(true);
        assertThat(load("first").tutorialPending()).isFalse();
        assertThat(load("second").tutorialPending()).isTrue();
        first.setTutorialSeen(false);
        assertThat(load("first").tutorialPending()).isTrue();
        assertThat(first.count()).isEqualTo(4);
    }

    @Test
    void plantAndUpgrade_persistOnlyForTheCurrentPlayer() {
        CollectionProgress progress = load("first");
        assertThat(progress.count()).isEqualTo(4);
        assertThat(progress.has(FieldEntry.CRIOLLA)).isTrue();
        assertThat(progress.has(FieldEntry.IBIA)).isTrue();
        assertThat(progress.portrait(FieldEntry.CUBIO)).endsWith(".locked");
        DefenseMatch match = DefenseMatch.start(start.layout(), start.path());
        Tower tower = match.placeTower(TowerKind.SPIKE_WALL, new GridPosition(3, 2));
        progress.observe(match);
        assertThat(progress.portrait(FieldEntry.CUBIO)).isEqualTo(FieldEntry.CUBIO.icon);
        assertThat(progress.has(FieldEntry.SHOT)).isFalse();
        match.upgradeTower(tower, UpgradeKind.EXTENDED_RANGE);
        progress.observe(match);
        CollectionProgress restored = load("first");
        assertThat(restored.has(FieldEntry.CUBIO)).isTrue();
        assertThat(restored.has(FieldEntry.SHOT)).isTrue();
        assertThat(restored.nextAnnouncement()).isNull();
        assertThat(load("second").count()).isEqualTo(4);
    }

    @Test
    void resolvedWasp_stillDiscoversTheNestAndAnnouncesEachEntryOnce() {
        CollectionProgress progress = load("first");
        DefenseMatch match = DefenseMatch.start(start.layout(), start.path());
        Enemy wasp = Enemy.spawn(new EnemyId(1), EnemyKind.BUZZ_CLOUD_MEMBER);
        match.addEnemy(wasp);
        wasp.takeDamage(1);
        wasp.markResolved();
        progress.observe(match);
        progress.observe(match);
        assertThat(progress.nextAnnouncement()).isEqualTo(FieldEntry.WASP);
        assertThat(progress.nextAnnouncement()).isEqualTo(FieldEntry.NEST);
        assertThat(progress.nextAnnouncement()).isNull();
    }

    @Test
    void chugua_requiresACompletedWave() {
        CollectionProgress progress = load("first");
        DefensePresenter presenter = new DefensePresenter(start, start.path(), waves, new DomainEventPublisher());
        presenter.callWave();
        for (int i = 0; i < 2000 && !presenter.isOver(); i++) {
            presenter.update(0.1f);
            progress.observe(presenter.match());
            assertThat(progress.has(FieldEntry.CHUGUA)).isEqualTo(presenter.match().wavesCleared() > 0);
        }
        assertThat(progress.has(FieldEntry.WORM)).isTrue();
        assertThat(progress.has(FieldEntry.CHUGUA)).isTrue();
    }
}
