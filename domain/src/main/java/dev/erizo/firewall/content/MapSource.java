package dev.erizo.firewall.content;

import java.util.List;

/** Supplies the level maps the game can be played on. */
public interface MapSource {

    /** Every map the source provides, ordered by id. */
    List<MapDefinition> maps();

    /** The map with the given id, rejecting an unknown id. */
    MapDefinition map(String mapId);
}
