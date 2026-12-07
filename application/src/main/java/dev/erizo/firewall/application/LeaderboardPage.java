package dev.erizo.firewall.application;

import dev.erizo.firewall.community.RankedEntry;
import java.util.Optional;

/** One page of a level's ranking, plus the asking agent's own entry when they are ranked. */
public record LeaderboardPage(Page<RankedEntry> entries, Optional<RankedEntry> requester) {
}
