package dev.erizo.firewall.api.web.dto;

/** The details of a command: the tile it targets and the tower, upgrade or strategy it names. */
public record CommandPayloadDto(Integer x, Integer y, String tower, String upgrade, String strategy) {
}
