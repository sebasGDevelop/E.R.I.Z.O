package dev.erizo.firewall.infrastructure.remote;

import com.fasterxml.jackson.databind.JsonNode;
import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.defense.InvalidMapException;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.shared.GridPosition;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Loads the levels the API serves, checking each map with the game's rules and skipping the ones that fail. */
public final class HttpMapSource implements MapSource {

    private static final System.Logger LOG = System.getLogger(HttpMapSource.class.getName());

    private final ApiClient api;

    public HttpMapSource(ApiClient api) {
        this.api = api;
    }

    @Override
    public List<MapDefinition> maps() {
        return api.getAll("maps").stream()
                .map(summary -> summary.path("id").asText())
                .map(this::validMap)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(MapDefinition::id))
                .toList();
    }

    @Override
    public MapDefinition map(String mapId) {
        try {
            MapDefinition map = toDefinition(api.get("maps/" + ApiClient.encoded(mapId)));
            MapTrace.of(map);
            return map;
        } catch (ApiProblemException refused) {
            if (refused.status() == 404) {
                throw new UnknownMapException("Unknown map: " + mapId);
            }
            throw refused;
        }
    }

    private Optional<MapDefinition> validMap(String mapId) {
        try {
            return Optional.of(map(mapId));
        } catch (InvalidMapException | IllegalArgumentException | UnknownMapException invalid) {
            LOG.log(Level.WARNING, "Skipping level {0} served by the API: {1}", mapId, invalid.getMessage());
            return Optional.empty();
        }
    }

    private static MapDefinition toDefinition(JsonNode map) {
        List<String> rows = new ArrayList<>();
        map.path("rows").forEach(row -> rows.add(row.asText()));
        List<PropPlacement> props = new ArrayList<>();
        map.path("props").forEach(prop -> props.add(new PropPlacement(prop.path("model").asText(null),
                new GridPosition(prop.path("x").asInt(), prop.path("y").asInt()), prop.path("quarterTurns").asInt())));
        return new MapDefinition(
                map.path("id").asText(null),
                map.path("name").asText(null),
                WireFormat.parse(Difficulty.class, map.path("difficulty").asText("easy")),
                map.path("startingBits").asInt(MapDefinition.DEFAULT_STARTING_BITS),
                map.path("theme").asText(null),
                rows,
                props);
    }
}
