package dev.erizo.firewall.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
}
