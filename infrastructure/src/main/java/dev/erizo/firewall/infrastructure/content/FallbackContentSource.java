package dev.erizo.firewall.infrastructure.content;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveSource;
import dev.erizo.firewall.infrastructure.remote.ApiUnavailableException;
import java.lang.System.Logger.Level;
import java.util.List;
import java.util.function.Supplier;

/**
 * Serves the levels and waves from the API, and the bundled ones once the API cannot be reached;
 * after the first failure it stays on the bundled content for the rest of the session.
 */
public final class FallbackContentSource implements MapSource, WaveSource {

    private static final System.Logger LOG = System.getLogger(FallbackContentSource.class.getName());

    private final MapSource remoteMaps;
    private final WaveSource remoteWaves;
    private final MapSource bundledMaps;
    private final WaveSource bundledWaves;
    private boolean offline;

    public FallbackContentSource(
            MapSource remoteMaps, WaveSource remoteWaves, MapSource bundledMaps, WaveSource bundledWaves) {
        this.remoteMaps = remoteMaps;
        this.remoteWaves = remoteWaves;
        this.bundledMaps = bundledMaps;
        this.bundledWaves = bundledWaves;
    }

    @Override
    public List<MapDefinition> maps() {
        return remoteOrBundled(remoteMaps::maps, bundledMaps::maps);
    }

    @Override
    public MapDefinition map(String mapId) {
        return remoteOrBundled(() -> remoteMaps.map(mapId), () -> bundledMaps.map(mapId));
    }

    @Override
    public List<WaveDefinition> loadWaves(String mapId) {
        return remoteOrBundled(() -> remoteWaves.loadWaves(mapId), () -> bundledWaves.loadWaves(mapId));
    }

    /** Whether the API was found unreachable and the bundled content is in use. */
    public boolean isOffline() {
        return offline;
    }

    private <T> T remoteOrBundled(Supplier<T> remote, Supplier<T> bundled) {
        if (offline) {
            return bundled.get();
        }
        try {
            return remote.get();
        } catch (ApiUnavailableException unreachable) {
            LOG.log(Level.WARNING, "Using the bundled content: {0}", unreachable.getMessage());
            offline = true;
            return bundled.get();
        }
    }
}
