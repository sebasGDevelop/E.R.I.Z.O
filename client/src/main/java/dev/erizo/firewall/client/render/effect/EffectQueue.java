package dev.erizo.firewall.client.render.effect;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/** Holds visual effects in the order they were enqueued until the renderer drains them. */
public final class EffectQueue {

    private final Deque<VisualEffect> effects = new ArrayDeque<>();

    /** Adds an effect to the back of the queue. */
    public void enqueue(VisualEffect effect) {
        effects.addLast(effect);
    }

    /** Removes and returns the oldest effect, or empty when the queue is empty. */
    public Optional<VisualEffect> poll() {
        return Optional.ofNullable(effects.pollFirst());
    }

    public boolean isEmpty() {
        return effects.isEmpty();
    }

    public int size() {
        return effects.size();
    }
}
