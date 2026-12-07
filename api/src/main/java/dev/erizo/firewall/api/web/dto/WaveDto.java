package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.content.WaveDefinition;
import java.util.List;

/** One wave of a level and its groups. */
public record WaveDto(int number, List<WaveGroupDto> groups) {

    /** The wave's number and groups. */
    public static WaveDto from(WaveDefinition wave) {
        return new WaveDto(wave.number(), wave.groups().stream().map(WaveGroupDto::from).toList());
    }
}