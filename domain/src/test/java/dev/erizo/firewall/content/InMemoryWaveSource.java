package dev.erizo.firewall.content;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A wave source holding each map's waves in memory, for tests that need waves without files or a server. */
public final class InMemoryWaveSource implements WaveSource {

    private final Map<String, List<WaveDefinition>> wavesByMap;

    public InMemoryWaveSource() {
        this.wavesByMap = new HashMap<>();
    }

    /** Stores the waves of a map, replacing any it held before. */
    public InMemoryWaveSource with(String mapId, List<WaveDefinition> waves) {
        wavesByMap.put(mapId, List.copyOf(waves));
        return this;
    }

    @Override
    public List<WaveDefinition> loadWaves(String mapId) {
        List<WaveDefinition> waves = wavesByMap.get(mapId);
        if (waves == null) {
            throw new UnknownMapException("No waves for map: " + mapId);
        }
        return waves;
    }
}
