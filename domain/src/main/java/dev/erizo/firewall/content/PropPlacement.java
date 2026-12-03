package dev.erizo.firewall.content;

import dev.erizo.firewall.shared.GridPosition;

/** A scenery prop placed on a tile, turned in quarter steps; it has no gameplay role. */
public record PropPlacement(String modelId, GridPosition position, int quarterTurns) {

    public PropPlacement {
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("Prop model id is required");
        }
        if (position == null) {
            throw new IllegalArgumentException("Prop " + modelId + ": position is required");
        }
        quarterTurns = Math.floorMod(quarterTurns, 4);
    }
}
