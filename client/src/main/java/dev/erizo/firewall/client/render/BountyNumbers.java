package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.DomainEventListener;
import dev.erizo.firewall.defense.EnemyDisinfected;
import dev.erizo.firewall.shared.EnemyId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Spawns a floating bounty number where each enemy is disinfected and ages them out. */
public final class BountyNumbers implements DomainEventListener {

    private final Function<EnemyId, Optional<WorldPoint>> enemyPositions;
    private final List<FloatingNumber> numbers = new ArrayList<>();

    public BountyNumbers(Function<EnemyId, Optional<WorldPoint>> enemyPositions) {
        this.enemyPositions = enemyPositions;
    }

    @Override
    public void onEnemyDisinfected(EnemyDisinfected event) {
        enemyPositions.apply(event.enemyId())
                .ifPresent(at -> numbers.add(FloatingNumber.bounty(event.bounty(), at)));
    }

    /** Ages every number by the frame time and drops the ones that have faded out. */
    public void update(float deltaSeconds) {
        numbers.forEach(number -> number.update(deltaSeconds));
        numbers.removeIf(FloatingNumber::isExpired);
    }

    /** The numbers still on screen. */
    public List<FloatingNumber> active() {
        return List.copyOf(numbers);
    }
}
