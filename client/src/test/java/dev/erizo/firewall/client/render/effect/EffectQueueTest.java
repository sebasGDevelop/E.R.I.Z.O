package dev.erizo.firewall.client.render.effect;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.client.render.WorldPoint;
import org.junit.jupiter.api.Test;

class EffectQueueTest {

    private final EffectQueue queue = new EffectQueue();

    private static VisualEffect effect(VisualEffectKind kind) {
        return new VisualEffect(kind, new WorldPoint(0f, 0f, 0f), "sfx.test");
    }

    @Test
    void poll_onEmptyQueue_returnsEmpty() {
        assertThat(queue.poll()).isEmpty();
    }

    @Test
    void poll_returnsEffectsInEnqueueOrder() {
        queue.enqueue(effect(VisualEffectKind.PLACE));
        queue.enqueue(effect(VisualEffectKind.FIRE));

        assertThat(queue.poll()).map(VisualEffect::kind).contains(VisualEffectKind.PLACE);
    }

    @Test
    void poll_removesTheReturnedEffect() {
        queue.enqueue(effect(VisualEffectKind.PLACE));

        queue.poll();

        assertThat(queue.isEmpty()).isTrue();
    }

    @Test
    void size_countsQueuedEffects() {
        queue.enqueue(effect(VisualEffectKind.PLACE));
        queue.enqueue(effect(VisualEffectKind.HIT));

        assertThat(queue.size()).isEqualTo(2);
    }
}
