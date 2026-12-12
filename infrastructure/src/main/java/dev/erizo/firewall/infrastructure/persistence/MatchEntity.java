package dev.erizo.firewall.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.shared.Seed;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.List;

/**
 * A submitted match row. The daily key, set only on daily matches, is unique so the database itself
 * refuses a second daily match of the same agent and day.
 */
@Entity
@Table(name = "matches",
        uniqueConstraints = {
                @UniqueConstraint(name = MatchEntity.DAILY_KEY_CONSTRAINT, columnNames = "daily_key"),
                @UniqueConstraint(name = "uk_matches_idempotency", columnNames = {"agent_id", "idempotency_key"})},
        indexes = {
                @Index(name = "ix_matches_agent", columnList = "agent_id"),
                @Index(name = "ix_matches_map", columnList = "map_id")})
class MatchEntity {

    static final String DAILY_KEY_CONSTRAINT = "uk_matches_daily";

    private static final TypeReference<List<CommandRow>> COMMANDS = new TypeReference<>() {};
    private static final int MAX_COMMANDS_JSON = 1_048_576;

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "agent_id", nullable = false, length = 64)
    private String agentId;

    @Column(name = "map_id", nullable = false, length = 64)
    private String mapId;

    @Column(nullable = false)
    private long seed;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_mode", nullable = false, length = 16)
    private MatchMode mode;

    @Column(name = "played_on", nullable = false)
    private LocalDate playedOn;

    @Column(name = "waves_cleared", nullable = false)
    private int wavesCleared;

    @Column(name = "node_integrity", nullable = false)
    private int nodeIntegrity;

    @Column(nullable = false)
    private long score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MatchStatus status;

    @Column(name = "commands_json", nullable = false, length = MAX_COMMANDS_JSON)
    private String commandsJson;

    @Column(name = "idempotency_key", length = 64)
    private String idempotencyKey;

    @Column(name = "daily_key", length = 96)
    private String dailyKey;

    protected MatchEntity() {
    }

    static MatchEntity from(MatchRecord match, String idempotencyKey, JsonColumns json) {
        MatchEntity entity = new MatchEntity();
        entity.id = match.id();
        entity.agentId = match.agentId();
        entity.mapId = match.mapId();
        entity.seed = match.seed().value();
        entity.mode = match.mode();
        entity.playedOn = match.date();
        entity.wavesCleared = match.wavesCleared();
        entity.nodeIntegrity = match.nodeIntegrity();
        entity.score = match.score();
        entity.status = match.status();
        entity.commandsJson = json.write(match.commands().stream().map(CommandRow::from).toList());
        entity.idempotencyKey = idempotencyKey;
        entity.dailyKey = match.mode() == MatchMode.DAILY ? match.agentId() + "/" + match.date() : null;
        return entity;
    }

    MatchRecord toRecord(JsonColumns json) {
        List<CommandRow> commands = json.read(commandsJson, COMMANDS);
        return new MatchRecord(id, agentId, mapId, new Seed(seed), mode, playedOn, wavesCleared, nodeIntegrity,
                score, status, commands.stream().map(CommandRow::toCommand).toList());
    }
}
