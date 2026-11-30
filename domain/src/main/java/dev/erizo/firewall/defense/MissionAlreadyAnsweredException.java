package dev.erizo.firewall.defense;

/** Thrown when a match receives a second answer for a mission it already settled. */
public class MissionAlreadyAnsweredException extends RuntimeException {

    public MissionAlreadyAnsweredException(String message) {
        super(message);
    }
}
