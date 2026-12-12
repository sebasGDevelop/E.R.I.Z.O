package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.application.TrainingAgentRepository;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveSource;
import java.util.List;

/** Serves the seeded levels, their waves and their training agents from the database. */
public final class JpaContentSource implements MapSource, WaveSource, TrainingAgentRepository {

    private final MapRows maps;
    private final WaveRows waves;
    private final TrainingAgentRows trainingAgents;
    private final JsonColumns json = new JsonColumns();

    JpaContentSource(MapRows maps, WaveRows waves, TrainingAgentRows trainingAgents) {
        this.maps = maps;
        this.waves = waves;
        this.trainingAgents = trainingAgents;
    }

    @Override
    public List<MapDefinition> maps() {
        return maps.findAllByOrderByIdAsc().stream().map(entity -> entity.toDefinition(json)).toList();
    }

    @Override
    public MapDefinition map(String mapId) {
        return maps.findById(mapId)
                .map(entity -> entity.toDefinition(json))
                .orElseThrow(() -> new UnknownMapException("Unknown map: " + mapId));
    }

    @Override
    public List<WaveDefinition> loadWaves(String mapId) {
        return waves.findByMapIdOrderByWaveNumberAsc(mapId).stream().map(entity -> entity.toDefinition(json)).toList();
    }

    @Override
    public List<LeaderboardEntry> findByMap(String mapId) {
        return trainingAgents.findByMapId(mapId).stream().map(TrainingAgentEntity::toEntry).toList();
    }
}