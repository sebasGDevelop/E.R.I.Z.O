package dev.erizo.firewall.infrastructure.content;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.community.Leaderboard;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.LeaderboardSource;
import dev.erizo.firewall.defense.ScoreCalculator;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** A weekly leaderboard of one level's built-in training agents, scored with the game's own score rules. */
public final class TrainingAgentLeaderboardSource implements LeaderboardSource {

    private static final double NORMAL_DAILY_MODIFIER = 1.0;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ScoreCalculator scoreCalculator = new ScoreCalculator();
    private final String mapId;
    private final String path;

    /** A leaderboard for the training agents of the given level in the bundled content. */
    public TrainingAgentLeaderboardSource(String mapId) {
        this("content", mapId);
    }

    /** A leaderboard for the training agents of the given level under a content root. */
    public TrainingAgentLeaderboardSource(String root, String mapId) {
        this.mapId = mapId;
        this.path = root + "/training-agents/" + mapId + ".json";
    }

    /** Whether the level has a training agent file at all. */
    public boolean hasSeedFile() {
        return getClass().getClassLoader().getResource(path) != null;
    }

    @Override
    public Leaderboard weekly() {
        return Leaderboard.forMap(mapId, readRows().stream().map(this::toEntry).toList());
    }

    List<TrainingAgentFileDto> readRows() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                throw new ContentLoadException("Content resource not found: " + path);
            }
            return objectMapper.readValue(stream, new TypeReference<List<TrainingAgentFileDto>>() {});
        } catch (IOException cause) {
            throw new ContentLoadException("Could not read content: " + path, cause);
        }
    }

    private LeaderboardEntry toEntry(TrainingAgentFileDto row) {
        long score = scoreCalculator.score(
                row.wavesCleared(),
                row.nodeIntegrity(),
                row.bitsLeft(),
                row.towersSold(),
                NORMAL_DAILY_MODIFIER);
        return LeaderboardEntry.trainingAgent(
                row.agentName(), mapId, row.wavesCleared(), row.nodeIntegrity(), score);
    }
}
