package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.web.dto.LeaderboardPageDto;
import dev.erizo.firewall.application.GetLeaderboardPageUseCase;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.community.LeaderboardPeriod;
import java.util.Optional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Ranks the agents of one level for a period. */
@RestController
@RequestMapping("/api/v1/leaderboards")
public class LeaderboardController {

    private final GetLeaderboardPageUseCase leaderboards;

    public LeaderboardController(GetLeaderboardPageUseCase leaderboards) {
        this.leaderboards = leaderboards;
    }

    /** One page of the board, with the asking agent's own entry when given and ranked. */
    @GetMapping("/{board}/entries")
    public LeaderboardPageDto entries(@PathVariable String board,
            @RequestParam("map") String mapId,
            @RequestParam(required = false) String group,
            @RequestParam(name = "agent", required = false) String requesterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        LeaderboardQuery query = new LeaderboardQuery(WireNames.parse(LeaderboardPeriod.class, board, "board"), mapId,
                Optional.ofNullable(group), Optional.ofNullable(requesterId), new PageQuery(page, size));
        return LeaderboardPageDto.from(leaderboards.page(query));
    }
}
