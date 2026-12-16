package dev.erizo.firewall.defense;

import java.util.ArrayList;
import java.util.List;

/** A publisher whose every event is also recorded in order, for tests that check what a match announced. */
final class RecordingEventPublisher {

    private final DomainEventPublisher publisher;
    private final List<DomainEvent> recorded;

    RecordingEventPublisher() {
        this.publisher = new DomainEventPublisher();
        this.recorded = new ArrayList<>();
        publisher.register(new Recorder());
    }

    DomainEventPublisher publisher() {
        return publisher;
    }

    List<DomainEvent> events() {
        return List.copyOf(recorded);
    }

    /** The recorded events of one type, in the order they were published. */
    <T extends DomainEvent> List<T> eventsOf(Class<T> type) {
        return recorded.stream().filter(type::isInstance).map(type::cast).toList();
    }

    private final class Recorder implements DomainEventListener {

        @Override
        public void onEnemyDisinfected(EnemyDisinfected event) {
            recorded.add(event);
        }

        @Override
        public void onTowerPlaced(TowerPlaced event) {
            recorded.add(event);
        }

        @Override
        public void onWaveCleared(WaveCleared event) {
            recorded.add(event);
        }

        @Override
        public void onWaveCalled(WaveCalled event) {
            recorded.add(event);
        }

        @Override
        public void onNodeDamaged(NodeDamaged event) {
            recorded.add(event);
        }
    }
}
