package dev.erizo.firewall.api.web.dto;

/** The body of a request to register an agent. */
public record AgentRegistrationDto(String alias, String group) {
}