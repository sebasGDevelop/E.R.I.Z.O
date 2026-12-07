package dev.erizo.firewall.community;

/** Thrown when the challenge of a day that has not come yet is requested. */
public class DailyChallengeNotPublishedException extends RuntimeException {

    public DailyChallengeNotPublishedException(String message) {
        super(message);
    }
}
