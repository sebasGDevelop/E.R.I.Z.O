package dev.erizo.firewall.infrastructure.remote;

import com.fasterxml.jackson.databind.JsonNode;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.content.WaveSource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Loads a level's waves from the API, in wave order. */
public final class HttpWaveSource implements WaveSource {

    private final ApiClient api;

    public HttpWaveSource(ApiClient api) {
        this.api = api;
    }

    @Override
    public List<WaveDefinition> loadWaves(String mapId) {
        try {
            return api.getAll("maps/" + ApiClient.encoded(mapId) + "/waves").stream()
                    .map(HttpWaveSource::toDefinition)
                    .sorted(Comparator.comparingInt(WaveDefinition::number))
                    .toList();
        } catch (ApiProblemException refused) {
            if (refused.status() == 404) {
                throw new UnknownMapException("Unknown map: " + mapId);
            }
            throw refused;
        }
    }

    private static WaveDefinition toDefinition(JsonNode wave) {
        List<WaveGroupDefinition> groups = new ArrayList<>();
        wave.path("groups").forEach(group -> groups.add(new WaveGroupDefinition(
                group.path("enemyType").asText(null),
                group.path("count").asInt(),
                group.path("intervalTicks").asInt(),
                group.path("delayTicks").asInt())));
        return new WaveDefinition(wave.path("number").asInt(), groups);
    }
}
