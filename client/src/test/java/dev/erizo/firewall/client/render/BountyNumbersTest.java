package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.EnemyDisinfected;
import dev.erizo.firewall.shared.EnemyId;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BountyNumbersTest {

    private static final WorldPoint WHERE = new WorldPoint(4f, 0f, 1f);

    @Test
    void onEnemyDisinfected_withKnownPosition_spawnsTheBountyNumber() {
        BountyNumbers numbers = new BountyNumbers(id -> Optional.of(WHERE));

        numbers.onEnemyDisinfected(new EnemyDisinfected(new EnemyId(3), 12));

        assertThat(numbers.active()).extracting(FloatingNumber::text).containsExactly("+12");
    }

    @Test
    void onEnemyDisinfected_withUnknownPosition_spawnsNothing() {
        BountyNumbers numbers = new BountyNumbers(id -> Optional.empty());

        numbers.onEnemyDisinfected(new EnemyDisinfected(new EnemyId(3), 12));

        assertThat(numbers.active()).isEmpty();
    }

    @Test
    void update_pastLifetime_removesTheNumber() {
        BountyNumbers numbers = new BountyNumbers(id -> Optional.of(WHERE));
        numbers.onEnemyDisinfected(new EnemyDisinfected(new EnemyId(3), 12));

        numbers.update(FloatingNumber.LIFETIME_SECONDS);

        assertThat(numbers.active()).isEmpty();
    }
}
