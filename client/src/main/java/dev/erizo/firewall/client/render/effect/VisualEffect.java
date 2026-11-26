package dev.erizo.firewall.client.render.effect;

import dev.erizo.firewall.client.render.WorldPoint;

/** A short visual effect to play at a world position, with its sound id. */
public record VisualEffect(VisualEffectKind kind, WorldPoint at, String soundId) {
}
