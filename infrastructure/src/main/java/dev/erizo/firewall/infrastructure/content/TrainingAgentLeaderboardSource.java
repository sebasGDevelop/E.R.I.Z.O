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

/** A weekly leaderboard of built-in training agents, scored with the game's own score rules. */
public final class TrainingAgentLeaderboardSource implements LeaderboardSource {

    private static final String DEFAULT_PATH = "content/training-agents.json";
    private static final double NORMAL_DAILY_MODIFIER = 1.0;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ScoreCalculator scoreCalculator = new ScoreCalculator();
    private final String path;

    public TrainingAgentLeaderboardSource() {
        this(DEFAULT_PATH);
    }

    public TrainingAgentLeaderboardSource(String path) {
        this.path = path;
    }

    @Override
    public Leaderboard weekly() {
        return Leaderboard.of(readRows().stream().map(this::toEntry).toList());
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
                row.missionsCompleted(),
                row.towersSold(),
                NORMAL_DAILY_MODIFIER);
        return LeaderboardEntry.trainingAgent(row.agentName(), score);
    }
}
