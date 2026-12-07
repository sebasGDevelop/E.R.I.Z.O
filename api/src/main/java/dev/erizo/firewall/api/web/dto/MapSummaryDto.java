package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.application.LevelSummary;

/** A level as the level list shows it. */
public record MapSummaryDto(String id, String name, String difficulty, int waves) {

    /** The level's card fields. */
    public static MapSummaryDto from(LevelSummary level) {
        return new MapSummaryDto(level.id(), level.name(), WireNames.of(level.difficulty()), level.waveCount());
    }
}