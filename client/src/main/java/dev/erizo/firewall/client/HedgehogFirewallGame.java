package dev.erizo.firewall.client;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import dev.erizo.firewall.application.PlayMissionUseCase;
import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.application.WeeklyLeaderboardUseCase;
import dev.erizo.firewall.client.assets.AssetManifest;
import dev.erizo.firewall.client.assets.AssetManifestLoader;
import dev.erizo.firewall.client.assets.GltfAssetCatalog;
import dev.erizo.firewall.client.assets.MissingAssetLog;
import dev.erizo.firewall.client.assets.PlaceholderFactory;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.client.mission.MissionOffer;
import dev.erizo.firewall.client.screen.AgentReportScreen;
import dev.erizo.firewall.client.screen.DefenseScreen;
import dev.erizo.firewall.client.screen.HeadquartersScreen;
import dev.erizo.firewall.client.screen.LeaderboardScreen;
import dev.erizo.firewall.client.screen.MapSelectScreen;
import dev.erizo.firewall.client.screen.ScreenFlow;
import dev.erizo.firewall.client.screen.ScreenId;
import dev.erizo.firewall.client.screen.UiStyles;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.ReleaseOneMap;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.infrastructure.content.TrainingAgentLeaderboardSource;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.missions.MissionFactory;
import dev.erizo.firewall.missions.MissionSchedule;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/** Wires the game together and moves between its screens. */
public final class HedgehogFirewallGame extends Game {

    private static final String PLAYER_NAME = "You";
    private static final String MANIFEST = "manifest.json";
    private static final String INTERCEPT_MISSION = "intercept-the-message";
    private static final String SEAL_MISSION = "is-this-seal-real";

    private final Map<ScreenId, Supplier<Screen>> screens = new EnumMap<>(ScreenId.class);
    private GltfAssetCatalog catalog;
    private UiStyles styles;
    private MatchResult lastResult;

    @Override
    public void create() {
        catalog = new GltfAssetCatalog(loadManifest(), Gdx.files::internal, new PlaceholderFactory(),
                new MissingAssetLog(message -> Gdx.app.log("assets", message)));
        styles = new UiStyles(catalog);
        JsonContentSource content = new JsonContentSource("content/waves.json", "content/missions.json");
        List<WaveDefinition> waves = content.loadWaves();
        List<Mission> missions = content.loadMissions().stream().map(new MissionFactory()::create).toList();
        ScreenFlow flow = new ScreenFlow(id -> Gdx.app.postRunnable(() -> switchTo(id)));
        registerScreens(flow, waves, missions);
        switchTo(ScreenId.HEADQUARTERS);
    }

    @Override
    public void dispose() {
        Optional.ofNullable(getScreen()).ifPresent(Screen::dispose);
        styles.dispose();
        catalog.dispose();
    }

    private void registerScreens(ScreenFlow flow, List<WaveDefinition> waves, List<Mission> missions) {
        MapLayout map = ReleaseOneMap.layout();
        EnemyPath path = ReleaseOneMap.path();
        StartMatchUseCase startMatch = new StartMatchUseCase(map, path, waves);
        WeeklyLeaderboardUseCase leaderboard = new WeeklyLeaderboardUseCase(new TrainingAgentLeaderboardSource());
        screens.put(ScreenId.HEADQUARTERS, () -> new HeadquartersScreen(styles, flow));
        screens.put(ScreenId.MAP_SELECT, () -> new MapSelectScreen(styles, flow, ReleaseOneMap.NAME, waves.size()));
        screens.put(ScreenId.DEFENSE, () -> new DefenseScreen(map, catalog, styles,
                events -> new DefensePresenter(startMatch, path, waves, new MissionOffer(schedule(missions)), events),
                new PlayMissionUseCase(),
                result -> {
                    lastResult = result;
                    flow.advance();
                }));
        screens.put(ScreenId.AGENT_REPORT, () -> new AgentReportScreen(styles, flow, lastResult, waves.size()));
        screens.put(ScreenId.LEADERBOARD, () -> new LeaderboardScreen(styles, flow, leaderboard.show(
                Optional.ofNullable(lastResult).map(result -> LeaderboardEntry.player(PLAYER_NAME, result.score())))));
    }

    private void switchTo(ScreenId id) {
        Screen previous = getScreen();
        setScreen(screens.get(id).get());
        if (previous != null) {
            previous.dispose();
        }
    }

    private static MissionSchedule schedule(List<Mission> missions) {
        return MissionSchedule.forReleaseOne(missionWithId(missions, INTERCEPT_MISSION),
                missionWithId(missions, SEAL_MISSION));
    }

    private static Mission missionWithId(List<Mission> missions, String id) {
        return missions.stream()
                .filter(mission -> mission.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Mission content is missing " + id));
    }

    private static AssetManifest loadManifest() {
        FileHandle file = Gdx.files.internal(MANIFEST);
        if (!file.exists()) {
            return new AssetManifestLoader().load(null);
        }
        try (InputStream input = file.read()) {
            return new AssetManifestLoader().load(input);
        } catch (IOException cause) {
            throw new UncheckedIOException(cause);
        }
    }
}
