package dev.erizo.firewall.community;

import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;

/** The challenge of one day: the same level, seed and wave modifier for every agent. */
public record DailyChallenge(LocalDate date, String mapId, Seed seed, WaveModifier modifier) {
}
