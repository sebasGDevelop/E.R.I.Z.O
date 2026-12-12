package dev.erizo.firewall.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;

/** A seeded level row with its tile rows and props stored as JSON. */
@Entity
@Table(name = "maps")
class MapEntity {

    private static final TypeReference<List<String>> ROWS = new TypeReference<>() {};
    private static final TypeReference<List<PropRow>> PROPS = new TypeReference<>() {};

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Difficulty difficulty;

    @Column(name = "starting_bits", nullable = false)
    private int startingBits;

    @Column(nullable = false, length = 64)
    private String theme;

    @Column(name = "rows_json", nullable = false, length = 1024)
    private String rowsJson;

    @Column(name = "props_json", nullable = false, length = 8192)
    private String propsJson;

    protected MapEntity() {
    }

    static MapEntity from(MapDefinition map, JsonColumns json) {
        MapEntity entity = new MapEntity();
        entity.id = map.id();
        entity.name = map.name();
        entity.difficulty = map.difficulty();
        entity.startingBits = map.startingBits();
        entity.theme = map.theme();
        entity.rowsJson = json.write(map.rows());
        entity.propsJson = json.write(map.props().stream().map(PropRow::from).toList());
        return entity;
    }

    String id() {
        return id;
    }

    MapDefinition toDefinition(JsonColumns json) {
        List<PropRow> props = json.read(propsJson, PROPS);
        return new MapDefinition(id, name, difficulty, startingBits, theme, json.read(rowsJson, ROWS),
                props.stream().map(PropRow::toPlacement).toList());
    }
}
