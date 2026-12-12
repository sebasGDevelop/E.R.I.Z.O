package dev.erizo.firewall.infrastructure.remote;

import com.fasterxml.jackson.databind.JsonNode;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.Profile;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Converts community data to and from the JSON shapes of the API contract. */
final class CommunityJson {

    private CommunityJson() {
    }

    static Map<String, Object> submissionBody(MatchSubmission submission) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("agentId", submission.agentId());
        body.put("mapId", submission.mapId());
        body.put("seed", submission.seed().value());
        body.put("mode", WireFormat.of(submission.mode()));
        body.put("wavesCleared", submission.wavesCleared());
        body.put("nodeIntegrity", submission.nodeIntegrity());
        body.put("clientScore", submission.clientScore());
        body.put("commands", submission.commands().stream().map(CommunityJson::commandBody).toList());
        return body;
    }

    static MatchRecord match(JsonNode match) {
        return new MatchRecord(
                match.path("id").asText(null),
                match.path("agentId").asText(null),
                match.path("mapId").asText(null),
                new Seed(match.path("seed").asLong()),
                WireFormat.parse(MatchMode.class, match.path("mode").asText()),
                LocalDate.parse(match.path("date").asText()),
                match.path("wavesCleared").asInt(),
                match.path("nodeIntegrity").asInt(),
                match.path("score").asLong(),
                WireFormat.parse(MatchStatus.class, match.path("status").asText()),
                List.of());
    }

    static RankedEntry rankedEntry(JsonNode entry) {
        return new RankedEntry(entry.path("rank").asInt(), new LeaderboardEntry(
                entry.path("alias").asText(null),
                entry.path("group").asText(null),
                entry.path("mapId").asText(null),
                entry.path("wavesCleared").asInt(),
                entry.path("nodeIntegrity").asInt(),
                entry.path("score").asLong(),
                entry.path("trainingAgent").asBoolean()));
    }

    static Profile profile(JsonNode profile) {
        return new Profile(
                profile.path("activeMinutes").asLong(),
                profile.path("matches").asInt(),
                profile.path("wins").asInt(),
                profile.path("bestScore").asLong(),
                profile.path("dailyStreak").asInt());
    }

    private static Map<String, Object> commandBody(RecordedCommand command) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("tick", command.tick());
        body.put("type", WireFormat.camelCaseOf(command.type()));
        Map<String, Object> payload = payloadOf(command);
        if (!payload.isEmpty()) {
            body.put("payload", payload);
        }
        return body;
    }

    private static Map<String, Object> payloadOf(RecordedCommand command) {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (command.position() != null) {
            payload.put("x", command.position().x());
            payload.put("y", command.position().y());
        }
        putName(payload, "tower", command.tower());
        putName(payload, "upgrade", command.upgrade());
        putName(payload, "strategy", command.strategy());
        return payload;
    }

    private static void putName(Map<String, Object> payload, String field, Enum<?> value) {
        if (value != null) {
            payload.put(field, WireFormat.of(value));
        }
    }
}
