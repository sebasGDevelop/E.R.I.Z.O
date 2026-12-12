package dev.erizo.firewall.infrastructure.content;

import dev.erizo.firewall.application.TrainingAgentRepository;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.RankedEntry;
import java.util.List;

/** The training agents bundled with the game; a level without a seed file has none. */
public final class BundledTrainingAgents implements TrainingAgentRepository {

    private final String root;

    /** The training agents of the bundled content. */
    public BundledTrainingAgents() {
        this("content");
    }

    /** The training agents under a content root. */
    public BundledTrainingAgents(String root) {
        this.root = root;
    }

    @Override
    public List<LeaderboardEntry> findByMap(String mapId) {
        TrainingAgentLeaderboardSource source = new TrainingAgentLeaderboardSource(root, mapId);
        if (!source.hasSeedFile()) {
            return List.of();
        }
        return source.weekly().ranked().stream().map(RankedEntry::entry).toList();
    }
}
