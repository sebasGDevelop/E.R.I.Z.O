package dev.erizo.firewall.api.web.dto;

/** The body of a token refresh. */
public record RefreshRequestDto(String refreshToken) {

    @Override
    public String toString() {
        return "RefreshRequestDto[refreshToken=hidden]";
    }
}
