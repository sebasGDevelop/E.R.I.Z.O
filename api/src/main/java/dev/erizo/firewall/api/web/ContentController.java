package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.web.dto.MapDto;
import dev.erizo.firewall.api.web.dto.MapSummaryDto;
import dev.erizo.firewall.api.web.dto.PageDto;
import dev.erizo.firewall.api.web.dto.TowerDto;
import dev.erizo.firewall.api.web.dto.WaveDto;
import dev.erizo.firewall.application.GetContentUseCase;
import dev.erizo.firewall.application.PageQuery;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Serves the levels, their waves and the tower catalog. */
@RestController
@RequestMapping("/api/v1")
public class ContentController {

    private final GetContentUseCase content;

    public ContentController(GetContentUseCase content) {
        this.content = content;
    }

    /** One page of the levels, easiest first. */
    @GetMapping("/maps")
    public PageDto<MapSummaryDto> maps(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageDto.from(content.levels(new PageQuery(page, size)), MapSummaryDto::from);
    }

    /** A level with its tiles and build spots. */
    @GetMapping("/maps/{mapId}")
    public MapDto map(@PathVariable String mapId) {
        return MapDto.from(content.map(mapId));
    }

    /** One page of a level's waves. */
    @GetMapping("/maps/{mapId}/waves")
    public PageDto<WaveDto> waves(@PathVariable String mapId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageDto.from(content.waves(mapId, new PageQuery(page, size)), WaveDto::from);
    }

    /** One page of the towers. */
    @GetMapping("/towers")
    public PageDto<TowerDto> towers(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageDto.from(content.towers(new PageQuery(page, size)), TowerDto::from);
    }
}
