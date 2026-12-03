package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.InvalidMapException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonContentSourceTest {

    private final JsonContentSource source = new JsonContentSource("test-content");
    private final JsonContentSource badSource = new JsonContentSource("bad-content");

    private static byte[] resourceBytes(String path) throws IOException {
        try (InputStream stream = JsonContentSourceTest.class.getClassLoader().getResourceAsStream(path)) {
            return stream.readAllBytes();
        }
    }

    private static void writeJar(Path jarFile) throws IOException {
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(jarFile))) {
            jar.putNextEntry(new JarEntry("jar-content/"));
            jar.closeEntry();
            jar.putNextEntry(new JarEntry("jar-content/maps/"));
            jar.closeEntry();
            jar.putNextEntry(new JarEntry("jar-content/maps/test-grove.json"));
            jar.write(resourceBytes("test-content/maps/test-grove.json"));
            jar.closeEntry();
        }
    }

    @Test
    void loadWaves_readsEveryWaveOfTheMap() {
        List<WaveDefinition> waves = source.loadWaves("test-grove");

        assertThat(waves).hasSize(2);
    }

    @Test
    void loadWaves_ordersWavesByNumber() {
        List<WaveDefinition> waves = source.loadWaves("test-grove");

        assertThat(waves.get(0).number()).isEqualTo(1);
    }

    @Test
    void loadWaves_mapsGroupFieldsFromJson() {
        List<WaveDefinition> waves = source.loadWaves("test-grove");

        assertThat(waves.get(0).groups().get(0).enemyType()).isEqualTo("wormy");
    }

    @Test
    void loadWaves_readsEveryGroupOfAWave() {
        List<WaveDefinition> waves = source.loadWaves("test-grove");

        assertThat(waves.get(0).groups()).hasSize(2);
    }

    @Test
    void loadWaves_mapWithoutWaveFile_isRejectedNamingTheFile() {
        assertThatThrownBy(() -> source.loadWaves("test-hollow"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessageContaining("test-content/waves/test-hollow.json");
    }

    @Test
    void loadWaves_bundledTreehouseGrove_hasEightWaves() {
        List<WaveDefinition> waves = new JsonContentSource().loadWaves("treehouse-grove");

        assertThat(waves).hasSize(8);
    }

    @Test
    void maps_listsEveryMapFileById() {
        List<String> ids = source.maps().stream().map(MapDefinition::id).toList();

        assertThat(ids).containsExactly("test-grove", "test-hollow");
    }

    @Test
    void maps_bundledContent_listsEveryLevel() {
        List<String> ids = new JsonContentSource().maps().stream().map(MapDefinition::id).toList();

        assertThat(ids).containsExactly("canopy-uplink", "root-cellar", "treehouse-grove");
    }

    @Test
    void map_readsTheDisplayName() {
        assertThat(source.map("test-hollow").name()).isEqualTo("Test Hollow");
    }

    @Test
    void map_readsEveryRow() {
        assertThat(source.map("test-hollow").rows()).hasSize(8).startsWith("############", "S...########");
    }

    @Test
    void map_readsTheDifficulty() {
        assertThat(source.map("test-grove").difficulty()).isEqualTo(Difficulty.EASY);
    }

    @Test
    void map_readsTheTheme() {
        assertThat(source.map("test-grove").theme()).isEqualTo("grove");
    }

    @Test
    void map_readsTheStartingBits() {
        assertThat(source.map("test-hollow").startingBits()).isEqualTo(130);
    }

    @Test
    void map_readsTheProps() {
        assertThat(source.map("test-hollow").props())
                .extracting(prop -> prop.modelId())
                .containsExactly("prop.fern");
    }

    @Test
    void map_withoutDifficulty_defaultsToEasy() {
        assertThat(new JsonContentSource().map("treehouse-grove").difficulty()).isEqualTo(Difficulty.EASY);
    }

    @Test
    void map_propOffScenery_isRejectedNamingTheProblem() {
        assertThatThrownBy(() -> badSource.map("prop-on-path"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessageContaining("must sit on a scenery tile")
                .hasCauseInstanceOf(InvalidMapException.class);
    }

    @Test
    void map_unknownId_isRejectedNamingTheFile() {
        assertThatThrownBy(() -> source.map("no-such-map"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessageContaining("test-content/maps/no-such-map.json");
    }

    @Test
    void map_idThatIsNotAMapId_isRejected() {
        assertThatThrownBy(() -> source.map("../training-agents"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessageContaining("Map id must be");
    }

    @Test
    void map_branchingPath_isRejectedNamingTheProblem() {
        assertThatThrownBy(() -> badSource.map("branching"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessage("Map branching: path at (5, 1) must continue to exactly one tile")
                .hasCauseInstanceOf(InvalidMapException.class);
    }

    @Test
    void map_wrongSize_isRejectedNamingTheProblem() {
        assertThatThrownBy(() -> badSource.map("short"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessage("Map short: must have exactly 8 rows, found 7");
    }

    @Test
    void map_fileDeclaringAnotherId_isRejected() {
        assertThatThrownBy(() -> badSource.map("other-name"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessage("Map file bad-content/maps/other-name.json declares id not-other-name");
    }

    @Test
    void map_malformedJson_isRejected() {
        assertThatThrownBy(() -> badSource.map("garbled"))
                .isInstanceOf(ContentLoadException.class)
                .hasMessageContaining("Could not read content");
    }

    @Test
    void maps_withABadMapFile_isRejected() {
        assertThatThrownBy(badSource::maps).isInstanceOf(ContentLoadException.class);
    }

    @Test
    void maps_missingFolder_isRejected() {
        assertThatThrownBy(new JsonContentSource("no-content")::maps)
                .isInstanceOf(ContentLoadException.class)
                .hasMessage("Content folder not found: no-content/maps");
    }

    @Test
    void maps_packagedInAJar_listsEveryMapFile(@TempDir Path folder) throws IOException {
        Path jarFile = folder.resolve("content.jar");
        writeJar(jarFile);

        try (URLClassLoader loader = new URLClassLoader(new URL[] {jarFile.toUri().toURL()}, null)) {
            List<MapDefinition> maps = new JsonContentSource("jar-content", loader).maps();

            assertThat(maps).extracting(MapDefinition::id).containsExactly("test-grove");
        }
    }
}
