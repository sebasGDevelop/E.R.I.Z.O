package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.shared.GridPosition;

/** A prop as the map table stores it. */
record PropRow(String model, int x, int y, int quarterTurns) {

    static PropRow from(PropPlacement prop) {
        return new PropRow(prop.modelId(), prop.position().x(), prop.position().y(), prop.quarterTurns());
    }

    PropPlacement toPlacement() {
        return new PropPlacement(model, new GridPosition(x, y), quarterTurns);
    }
}
