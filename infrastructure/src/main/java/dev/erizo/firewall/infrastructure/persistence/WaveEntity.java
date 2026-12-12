package dev.erizo.firewall.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import dev.erizo.firewall.content.WaveDefinition;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.List;

/** A seeded wave row of one level with its groups stored as JSON. */
@Entity
@Table(name = "waves",
        uniqueConstraints = @UniqueConstraint(name = "uk_waves_number", columnNames = {"map_id", "wave_number"}))
class WaveEntity {

    private static final TypeReference<List<GroupRow>> GROUPS = new TypeReference<>() {};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "map_id", nullable = false, length = 64)
    private String mapId;

    @Column(name = "wave_number", nullable = false)
    private int waveNumber;

    @Column(name = "groups_json", nullable = false, length = 8192)
    private String groupsJson;

    protected WaveEntity() {
    }

    static WaveEntity from(String mapId, WaveDefinition wave, JsonColumns json) {
        WaveEntity entity = new WaveEntity();
        entity.mapId = mapId;
        entity.waveNumber = wave.number();
        entity.groupsJson = json.write(wave.groups().stream().map(GroupRow::from).toList());
        return entity;
    }

    WaveDefinition toDefinition(JsonColumns json) {
        List<GroupRow> groups = json.read(groupsJson, GROUPS);
        return new WaveDefinition(waveNumber, groups.stream().map(GroupRow::toDefinition).toList());
    }
}
