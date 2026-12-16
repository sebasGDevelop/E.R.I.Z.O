package dev.erizo.firewall.defense;

import dev.erizo.firewall.shared.GridPosition;

/** The actual impact point before the target moves or is removed from play. */
public record TowerHit(TowerKind kind, GridPosition source, double targetProgress) implements DomainEvent {
    @Override
    public void dispatchTo(DomainEventListener listener) {
        listener.onTowerHit(this);
    }
}
