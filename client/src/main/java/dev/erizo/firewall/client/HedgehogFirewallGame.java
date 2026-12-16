package dev.erizo.firewall.client;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import dev.erizo.firewall.application.ListLevelsUseCase;
import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.client.assets.AssetManifest;
import dev.erizo.firewall.client.assets.AssetManifestLoader;
import dev.erizo.firewall.client.assets.GltfAssetCatalog;
import dev.erizo.firewall.client.assets.MissingAssetLog;
import dev.erizo.firewall.client.assets.PlaceholderFactory;
import dev.erizo.firewall.client.defense.CampaignDifficulty;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.client.hud.CampaignProgress;
import dev.erizo.firewall.client.hud.CollectionProgress;
import dev.erizo.firewall.client.screen.AgentReportScreen;
import dev.erizo.firewall.client.screen.DefenseScreen;
import dev.erizo.firewall.client.screen.HeadquartersScreen;
import dev.erizo.firewall.client.screen.LeaderboardScreen;
import dev.erizo.firewall.client.screen.MapSelectScreen;
import dev.erizo.firewall.client.screen.ScreenFlow;
import dev.erizo.firewall.client.screen.ScreenId;
import dev.erizo.firewall.client.screen.UiStyles;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.MatchResult;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** Wires the game together and moves between its screens. */
public final class HedgehogFirewallGame extends Game {

    private static final String MANIFEST = "manifest.json";

    private final Map<ScreenId, Supplier<Screen>> screens = new EnumMap<>(ScreenId.class);
    private GltfAssetCatalog catalog;
    private UiStyles styles;
    private ScreenFlow flow;
    private CommunityWiring community;
    private CollectionProgress progress;
    private CampaignProgress campaign;
    private DefensePresenter livePresenter;
    private MatchResult lastResult;
    private MapDefinition chosenMap;
    private List<WaveDefinition> chosenWaves;

    @Override
    public void create() {
        catalog = new GltfAssetCatalog(loadManifest(), Gdx.files::internal, new PlaceholderFactory(),
                new MissingAssetLog(message -> Gdx.app.log("assets", message)));
        styles = new UiStyles(catalog);
        flow = new ScreenFlow(id -> Gdx.app.postRunnable(() -> switchTo(id)));
        community = new CommunityWiring(ApiSettings.fromSystem(), Clock.systemUTC());
        String player = UUID.nameUUIDFromBytes(community.agentId().getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
        progress = new CollectionProgress(Gdx.app.getPreferences("erizo-huerta-" + player));
        ListLevelsUseCase levels = new ListLevelsUseCase(community.maps(), community.waves());
        campaign = new CampaignProgress(Gdx.app.getPreferences("erizo-campana-" + player), levels.list());
        registerScreens(flow);
        switchTo(ScreenId.HEADQUARTERS);
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            styles.options().toggleFullscreen();
        }
        super.render();
    }

    @Override
    public void dispose() {
        Optional.ofNullable(getScreen()).ifPresent(Screen::dispose);
        styles.dispose();
        catalog.dispose();
    }

    private void registerScreens(ScreenFlow flow) {
        screens.put(ScreenId.HEADQUARTERS, () -> new HeadquartersScreen(styles, flow, progress));
        screens.put(ScreenId.MAP_SELECT,
                () -> new MapSelectScreen(styles, flow, campaign, progress));
        screens.put(ScreenId.DEFENSE, () -> defenseScreen(flow));
        screens.put(ScreenId.AGENT_REPORT, () -> new AgentReportScreen(styles, flow, lastResult, campaign));
        screens.put(ScreenId.LEADERBOARD, this::leaderboardScreen);
    }

    private Screen leaderboardScreen() {
        return new LeaderboardScreen(styles, flow, MapSelectScreen.levelName(chosenMap.id(), chosenMap.name()),
                community.leaderboard().weekly(chosenMap.id(), community.agentId()));
    }

    private void finish(DefensePresenter presenter, MatchResult result) {
        lastResult = result;
        campaign.record(result);
        if (campaign.difficulty() != CampaignDifficulty.CLASSIC) {
            return;
        }
        community.recordMatch().record(community.agentId(), chosenMap.id(), result, presenter.recordedCommands(),
                UUID.randomUUID().toString());
    }

    private Screen defenseScreen(ScreenFlow flow) {
        var selected = campaign.levels().get(campaign.selected());
        var difficulty = campaign.difficulty();
        chosenMap = difficulty.prepare(community.maps().map(selected.id()));
        chosenWaves = difficulty.prepare(community.waves().loadWaves(selected.id()));
        progress.clearAnnouncements();
        String level = MapSelectScreen.levelName(selected.id(), selected.name()) + "   /   " + difficulty.label;
        StartMatchUseCase startMatch = new StartMatchUseCase(chosenMap, chosenWaves);
        return new DefenseScreen(startMatch.layout(), catalog, styles, progress, flow, level,
                events -> livePresenter = new DefensePresenter(startMatch, startMatch.path(), chosenWaves, events),
                result -> {
                    finish(livePresenter, result);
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
