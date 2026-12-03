package dev.erizo.firewall.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapDefinitionTest {

    @Test
    void new_blankId_isRejected() {
        assertThatThrownBy(() -> new MapDefinition(" ", "Test Grove", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_blankName_isRejected() {
        assertThatThrownBy(() -> new MapDefinition("test-grove", "", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_withoutRows_holdsNoRows() {
        assertThat(new MapDefinition("test-grove", "Test Grove", null).rows()).isEmpty();
    }

    @Test
    void rows_laterChangeToTheSourceList_isNotSeen() {
        List<String> rows = new ArrayList<>(List.of("S..........N"));
        MapDefinition definition = new MapDefinition("test-grove", "Test Grove", rows);

        rows.clear();

        assertThat(definition.rows()).containsExactly("S..........N");
    }

    @Test
    void new_withoutTheme_defaultsThemeToTheId() {
        assertThat(new MapDefinition("test-grove", "Test Grove", List.of("S..........N")).theme())
                .isEqualTo("test-grove");
    }

    @Test
    void new_withoutProps_holdsNoProps() {
        assertThat(new MapDefinition("test-grove", "Test Grove", List.of("S..........N")).props()).isEmpty();
    }

    @Test
    void props_laterChangeToTheSourceList_isNotSeen() {
        List<PropPlacement> props = new ArrayList<>(
                List.of(new PropPlacement("prop.fern", new GridPosition(0, 0), 0)));
        MapDefinition definition = new MapDefinition(
                "test-grove", "Test Grove", Difficulty.EASY, 100, "test-grove", List.of(), props);

        props.clear();

        assertThat(definition.props()).hasSize(1);
    }
}
