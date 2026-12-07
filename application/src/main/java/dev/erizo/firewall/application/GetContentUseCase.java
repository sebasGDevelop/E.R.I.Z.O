package dev.erizo.firewall.application;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveSource;
import dev.erizo.firewall.defense.TowerKind;
import java.util.Arrays;

/** Serves the levels, their waves and the tower catalog. */
public final class GetContentUseCase {

    private final MapSource maps;
    private final WaveSource waves;
    private final ListLevelsUseCase levels;

    public GetContentUseCase(MapSource maps, WaveSource waves) {
        this.maps = maps;
        this.waves = waves;
        this.levels = new ListLevelsUseCase(maps, waves);
    }

    /** One page of the levels, easiest first. */
    public Page<LevelSummary> levels(PageQuery query) {
        return Page.of(levels.list(), query);
    }

    /** The level with the given id, rejecting an unknown id. */
    public MapDefinition map(String mapId) {
        return maps.map(mapId);
    }

    /** One page of a level's waves in order, rejecting an unknown level. */
    public Page<WaveDefinition> waves(String mapId, PageQuery query) {
        return Page.of(waves.loadWaves(maps.map(mapId).id()), query);
    }

    /** One page of the towers that can be placed. */
    public Page<TowerKind> towers(PageQuery query) {
        return Page.of(Arrays.asList(TowerKind.values()), query);
    }
}
