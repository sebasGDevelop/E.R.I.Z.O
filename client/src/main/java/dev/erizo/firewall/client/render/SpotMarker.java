package dev.erizo.firewall.client.render;

import dev.erizo.firewall.shared.GridPosition;

/** A ring drawn on a free build spot, highlighted while the pointer is over it. */
public record SpotMarker(GridPosition position, boolean highlighted) {
}
