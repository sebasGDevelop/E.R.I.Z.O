package dev.erizo.firewall.client;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import dev.erizo.firewall.application.ListLevelsUseCase;
import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.application.WeeklyLeaderboardUseCase;
import dev.erizo.firewall.client.assets.AssetManifest;
import dev.erizo.firewall.client.assets.AssetManifestLoader;
import dev.erizo.firewall.client.assets.GltfAssetCatalog;
import dev.erizo.firewall.client.assets.MissingAssetLog;
import dev.erizo.firewall.client.assets.PlaceholderFactory;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.client.screen.AgentReportScreen;
import dev.erizo.firewall.client.screen.DefenseScreen;
import dev.erizo.firewall.client.screen.HeadquartersScreen;
import dev.erizo.firewall.client.screen.LeaderboardScreen;
import dev.erizo.firewall.client.screen.MapSelectScreen;
import dev.erizo.firewall.client.screen.ScreenFlow;
import dev.erizo.firewall.client.screen.ScreenId;
import dev.erizo.firewall.client.screen.UiStyles;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.infrastructure.content.TrainingAgentLeaderboardSource;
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

    private final Map<ScreenId, Supplier<Screen>> screens = new EnumMap<>(ScreenId.class);
    private GltfAssetCatalog catalog;
    private UiStyles styles;
    private ScreenFlow flow;
    private MatchResult lastResult;
    private MapDefinition chosenMap;
    private List<WaveDefinition> chosenWaves;

    @Override
    public void create() {
        catalog = new GltfAssetCatalog(loadManifest(), Gdx.files::internal, new PlaceholderFactory(),
                new MissingAssetLog(message -> Gdx.app.log("assets", message)));
        styles = new UiStyles(catalog);
        flow = new ScreenFlow(id -> Gdx.app.postRunnable(() -> switchTo(id)));
        registerScreens(flow, new JsonContentSource());
        switchTo(ScreenId.HEADQUARTERS);
    }

    @Override
    public void dispose() {
        Optional.ofNullable(getScreen()).ifPresent(Screen::dispose);
        styles.dispose();
        catalog.dispose();
    }

    private void registerScreens(ScreenFlow flow, JsonContentSource content) {
        ListLevelsUseCase levels = new ListLevelsUseCase(content, content);
        screens.put(ScreenId.HEADQUARTERS, () -> new HeadquartersScreen(styles, flow));
        screens.put(ScreenId.MAP_SELECT,
                () -> new MapSelectScreen(styles, flow, catalog, levels.list(), id -> choose(content, id)));
        screens.put(ScreenId.DEFENSE, () -> defenseScreen(flow));
        screens.put(ScreenId.AGENT_REPORT, () -> new AgentReportScreen(styles, flow, lastResult, chosenWaves.size()));
        screens.put(ScreenId.LEADERBOARD, this::leaderboardScreen);
    }

    private Screen leaderboardScreen() {
        WeeklyLeaderboardUseCase leaderboard =
                new WeeklyLeaderboardUseCase(new TrainingAgentLeaderboardSource(chosenMap.id()));
        return new LeaderboardScreen(styles, flow, chosenMap.name(), leaderboard.show(
                Optional.ofNullable(lastResult).map(this::playerEntry)));
    }

    private LeaderboardEntry playerEntry(MatchResult result) {
        return LeaderboardEntry.player(PLAYER_NAME, null, chosenMap.id(),
                result.wavesCleared(), result.nodeIntegrity(), result.score());
    }

    private void choose(JsonContentSource content, String mapId) {
        chosenMap = content.map(mapId);
        chosenWaves = content.loadWaves(mapId);
    }

    private Screen defenseScreen(ScreenFlow flow) {
        StartMatchUseCase startMatch = new StartMatchUseCase(chosenMap, chosenWaves);
        return new DefenseScreen(startMatch.layout(), catalog, styles,
                events -> new DefensePresenter(startMatch, startMatch.path(), chosenWaves, events),
                result -> {
                    lastResult = result;
                    flow.advance();
                });
    }

    private void switchTo(ScreenId id) {
        Screen previous = getScreen();
        setScreen(screens.get(id).get());
        if (previous != null) {
            previous.dispose();
        }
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
