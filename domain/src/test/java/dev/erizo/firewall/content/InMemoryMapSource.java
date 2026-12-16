package dev.erizo.firewall.content;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A map source holding its maps in memory, for tests that need levels without files or a server. */
public final class InMemoryMapSource implements MapSource {

    private final Map<String, MapDefinition> maps;

    public InMemoryMapSource(MapDefinition... definitions) {
        this.maps = new LinkedHashMap<>();
        for (MapDefinition definition : definitions) {
            maps.put(definition.id(), definition);
        }
    }

    @Override
    public List<MapDefinition> maps() {
        return maps.values().stream().sorted(Comparator.comparing(MapDefinition::id)).toList();
    }

    @Override
    public MapDefinition map(String mapId) {
        MapDefinition definition = maps.get(mapId);
        if (definition == null) {
            throw new UnknownMapException("Unknown map: " + mapId);
        }
        return definition;
    }
}
