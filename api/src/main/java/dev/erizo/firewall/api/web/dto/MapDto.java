package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.content.MapDefinition;
import java.util.List;

/** A level with its tile rows, where B marks a build spot, and its props. */
public record MapDto(
        String id,
        String name,
        String difficulty,
        int startingBits,
        String theme,
        List<String> rows,
        List<PropDto> props) {

    /** The whole level. */
    public static MapDto from(MapDefinition map) {
        return new MapDto(map.id(), map.name(), WireNames.of(map.difficulty()), map.startingBits(), map.theme(),
                map.rows(), map.props().stream().map(PropDto::from).toList());
    }
}