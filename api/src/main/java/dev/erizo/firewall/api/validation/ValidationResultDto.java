package dev.erizo.firewall.api.validation;

/** The match validator's answer. */
public record ValidationResultDto(boolean valid, long serverScore, String reason) {
}
