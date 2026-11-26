package dev.erizo.firewall.client.assets;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Reports a missing asset id at most once, so a placeholder never floods the log.
 */
public final class MissingAssetLog {

    private final Set<String> warned = new HashSet<>();
    private final Consumer<String> sink;

    public MissingAssetLog(Consumer<String> sink) {
        this.sink = sink;
    }

    /** Emits a warning for the id the first time it is seen and ignores later reports of the same id. */
    public void reportMissing(AssetKind kind, String id) {
        String key = kind + ":" + id;
        if (warned.add(key)) {
            sink.accept("Missing " + kind + " asset: " + id);
        }
    }
}
