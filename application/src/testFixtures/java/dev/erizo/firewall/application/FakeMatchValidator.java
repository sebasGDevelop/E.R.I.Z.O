package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchRecord;
import java.util.Optional;

/** A match validator that answers with a verdict tests choose, unreachable until one is set. */
public final class FakeMatchValidator implements MatchValidator {

    private Optional<MatchVerdict> verdict = Optional.empty();
    private double lastScoreMultiplier;
    private String lastWaveSetVersion;

    /** Answers every later match with the given verdict. */
    public void answer(MatchVerdict next) {
        verdict = Optional.of(next);
    }

    @Override
    public Optional<MatchVerdict> validate(MatchRecord match, String waveSetVersion, double scoreMultiplier) {
        lastWaveSetVersion = waveSetVersion;
        lastScoreMultiplier = scoreMultiplier;
        return verdict;
    }

    public double lastScoreMultiplier() {
        return lastScoreMultiplier;
    }

    public String lastWaveSetVersion() {
        return lastWaveSetVersion;
    }
}
