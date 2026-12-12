package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.UnknownEnemyTypeException;
import dev.erizo.firewall.infrastructure.content.ContentLoadException;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.infrastructure.content.TrainingAgentLeaderboardSource;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Replaces the stored levels, waves and training agents with the content files the client bundles,
 * refusing any level whose map or waves do not pass the game's checks.
 */
public final class ContentSeeder {

    private static final System.Logger LOG = System.getLogger(ContentSeeder.class.getName());

    private final String root;
    private final MapRows maps;
    private final WaveRows waves;
    private final TrainingAgentRows trainingAgents;
    private final JsonColumns json = new JsonColumns();

    ContentSeeder(String root, MapRows maps, WaveRows waves, TrainingAgentRows trainingAgents) {
        this.root = root;
        this.maps = maps;
        this.waves = waves;
        this.trainingAgents = trainingAgents;
    }

    /** Seeds every valid level and returns the ids of the levels it stored. */
    public List<String> seed() {
        trainingAgents.deleteAllInBatch();
        waves.deleteAllInBatch();
        maps.deleteAllInBatch();
        JsonContentSource content = new JsonContentSource(root);
        List<String> seeded = new ArrayList<>();
        for (String mapId : content.mapIds()) {
            checkedLevel(content, mapId).ifPresent(level -> {
                store(level);
                seeded.add(mapId);
            });
        }
        LOG.log(Level.INFO, "Seeded levels {0}", seeded);
        return List.copyOf(seeded);
    }

    private Optional<SeedLevel> checkedLevel(JsonContentSource content, String mapId) {
        try {
            MapDefinition map = content.map(mapId);
            List<WaveDefinition> levelWaves = content.loadWaves(mapId);
            levelWaves.forEach(ContentSeeder::requireKnownEnemies);
            return Optional.of(new SeedLevel(map, levelWaves, trainingAgentsOf(mapId)));
        } catch (ContentLoadException | UnknownEnemyTypeException | IllegalArgumentException refused) {
            LOG.log(Level.WARNING, "Level {0} was not seeded: {1}", mapId, refused.getMessage());
            return Optional.empty();
        }
    }

    private List<LeaderboardEntry> trainingAgentsOf(String mapId) {
        TrainingAgentLeaderboardSource source = new TrainingAgentLeaderboardSource(root, mapId);
        if (!source.hasSeedFile()) {
            return List.of();
        }
        return source.weekly().ranked().stream().map(RankedEntry::entry).toList();
    }

    private static void requireKnownEnemies(WaveDefinition wave) {
        wave.groups().forEach(group -> EnemyKind.fromContentId(group.enemyType()));
    }

    private void store(SeedLevel level) {
        String mapId = level.map().id();
        maps.save(MapEntity.from(level.map(), json));
        waves.saveAll(level.waves().stream().map(wave -> WaveEntity.from(mapId, wave, json)).toList());
        trainingAgents.saveAll(level.trainingAgents().stream().map(TrainingAgentEntity::from).toList());
    }

    private record SeedLevel(MapDefinition map, List<WaveDefinition> waves, List<LeaderboardEntry> trainingAgents) {
    }
}
