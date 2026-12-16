package dev.erizo.firewall.defense;

/** Reacts to the events a match publishes, overriding only the ones it cares about. */
public interface DomainEventListener {

    default void onEnemyDisinfected(EnemyDisinfected event) {
    }

    default void onTowerHit(TowerHit event) {
    }

    default void onTowerPlaced(TowerPlaced event) {
    }

    default void onWaveCleared(WaveCleared event) {
    }

    default void onWaveCalled(WaveCalled event) {
    }

    default void onNodeDamaged(NodeDamaged event) {
    }
}
