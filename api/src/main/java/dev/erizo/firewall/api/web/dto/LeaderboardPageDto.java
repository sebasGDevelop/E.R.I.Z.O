package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.Page;
import dev.erizo.firewall.community.RankedEntry;
import java.util.List;

/** One page of a leaderboard plus the asking agent's own entry when they are ranked. */
public record LeaderboardPageDto(
        List<LeaderboardEntryDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        LeaderboardEntryDto requester) {

    /** The page and the requester's entry, if any. */
    public static LeaderboardPageDto from(LeaderboardPage board) {
        Page<RankedEntry> entries = board.entries();
        return new LeaderboardPageDto(
                entries.content().stream().map(LeaderboardEntryDto::from).toList(),
                entries.page(),
                entries.size(),
                entries.totalElements(),
                entries.totalPages(),
                board.requester().map(LeaderboardEntryDto::from).orElse(null));
    }
}
