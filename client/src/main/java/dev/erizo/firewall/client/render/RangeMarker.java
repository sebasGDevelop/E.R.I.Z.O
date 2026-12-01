package dev.erizo.firewall.client.render;

import dev.erizo.firewall.shared.GridPosition;

/** A range circle to draw on the ground: around a selected tower, or around a spot while picking a tower. */
public record RangeMarker(GridPosition center, double rangeTiles) {
}
