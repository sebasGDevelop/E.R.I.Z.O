package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.content.WaveGroupDefinition;

/** One group of bugs within a wave. */
public record WaveGroupDto(String enemyType, int count, int intervalTicks, int delayTicks) {

    /** The group's bug type and timing. */
    public static WaveGroupDto from(WaveGroupDefinition group) {
        return new WaveGroupDto(group.enemyType(), group.count(), group.intervalTicks(), group.delayTicks());
    }
}