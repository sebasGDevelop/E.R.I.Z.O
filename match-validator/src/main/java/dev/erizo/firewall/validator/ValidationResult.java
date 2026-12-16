package dev.erizo.firewall.validator;

/** Whether the replay reached the claimed score, the score it reached and why a match was rejected. */
public record ValidationResult(boolean valid, long serverScore, String reason) {

    /** The replay reached the claimed score. */
    public static ValidationResult confirmed(long serverScore) {
        return new ValidationResult(true, serverScore, null);
    }

    /** The match is rejected for the given reason. */
    public static ValidationResult rejected(long serverScore, String reason) {
        return new ValidationResult(false, serverScore, reason);
    }
}
