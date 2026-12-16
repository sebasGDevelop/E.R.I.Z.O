package dev.erizo.firewall.api.web.dto;

/** The body of a login: the agent's alias and password. */
public record SessionRequestDto(String alias, String password) {

    @Override
    public String toString() {
        return "SessionRequestDto[alias=" + alias + "]";
    }
}
