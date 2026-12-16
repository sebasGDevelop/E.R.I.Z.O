package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchRecord;
import java.util.Optional;

/** Replays a submitted match elsewhere to check its score. */
public interface MatchValidator {

    /** The verdict on the match played on the given wave set version, or empty when the validator is unreachable. */
    Optional<MatchVerdict> validate(MatchRecord match, String waveSetVersion, double scoreMultiplier);
}
