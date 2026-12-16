package dev.erizo.firewall.application;

/** Whether a replay confirmed a match's score, the score it reached and why it was rejected. */
public record MatchVerdict(boolean valid, long serverScore, String reason) {
}
