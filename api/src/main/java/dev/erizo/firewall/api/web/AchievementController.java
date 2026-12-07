package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.web.dto.AchievementDto;
import dev.erizo.firewall.api.web.dto.PageDto;
import dev.erizo.firewall.api.web.dto.UnlockedAchievementDto;
import dev.erizo.firewall.application.AchievementsUseCase;
import dev.erizo.firewall.application.PageQuery;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Lists the achievements and the ones each agent has unlocked. */
@RestController
@RequestMapping("/api/v1")
public class AchievementController {

    private final AchievementsUseCase achievements;

    public AchievementController(AchievementsUseCase achievements) {
        this.achievements = achievements;
    }

    /** One page of every achievement. */
    @GetMapping("/achievements")
    public PageDto<AchievementDto> catalog(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageDto.from(achievements.catalog(new PageQuery(page, size)), AchievementDto::from);
    }

    /** One page of the achievements the agent unlocked. */
    @GetMapping("/agents/{agentId}/achievements")
    public PageDto<UnlockedAchievementDto> unlocked(@PathVariable String agentId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageDto.from(achievements.unlockedBy(agentId, new PageQuery(page, size)), UnlockedAchievementDto::from);
    }
}
