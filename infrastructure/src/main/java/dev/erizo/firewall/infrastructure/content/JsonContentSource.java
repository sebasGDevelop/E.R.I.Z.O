package dev.erizo.firewall.infrastructure.content;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.content.WaveSource;
import dev.erizo.firewall.defense.InvalidMapException;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.shared.GridPosition;
import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/** Loads maps from {@code <root>/maps/<mapId>.json} and their waves from {@code <root>/waves/<mapId>.json}. */
public final class JsonContentSource implements MapSource, WaveSource {

    private static final String DEFAULT_ROOT = "content";
    private static final String JSON = ".json";
    private static final Pattern MAP_ID = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String root;
    private final ClassLoader loader;
    private final ClasspathFolder folder;

    public JsonContentSource() {
        this(DEFAULT_ROOT);
    }

    public JsonContentSource(String root) {
        this(root, JsonContentSource.class.getClassLoader());
    }

    JsonContentSource(String root, ClassLoader loader) {
        this.root = root;
        this.loader = loader;
        this.folder = new ClasspathFolder(loader);
    }

    @Override
    public List<MapDefinition> maps() {
        return mapIds().stream().map(this::map).toList();
    }

    /** The ids of every map file, sorted, without reading or checking the files. */
    public List<String> mapIds() {
        return folder.fileNames(root + "/maps").stream()
                .filter(name -> name.endsWith(JSON))
                .map(name -> name.substring(0, name.length() - JSON.length()))
                .toList();
    }

    @Override
    public MapDefinition map(String mapId) {
        String path = root + "/maps/" + requireMapId(mapId) + JSON;
        MapFileDto dto = read(path, new TypeReference<MapFileDto>() {});
        if (!mapId.equals(dto.id())) {
            throw new ContentLoadException("Map file " + path + " declares id " + dto.id());
        }
        return checked(dto);
    }

    @Override
    public List<WaveDefinition> loadWaves(String mapId) {
        String path = root + "/waves/" + requireMapId(mapId) + JSON;
        List<WaveFileDto> dtos = read(path, new TypeReference<List<WaveFileDto>>() {});
        return dtos.stream()
                .sorted(Comparator.comparingInt(WaveFileDto::number))
                .map(JsonContentSource::toWaveDefinition)
                .toList();
    }

    private <T> T read(String resourcePath, TypeReference<T> type) {
        try (InputStream stream = loader.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new ContentLoadException("Content resource not found: " + resourcePath);
            }
            return objectMapper.readValue(stream, type);
        } catch (IOException cause) {
            throw new ContentLoadException("Could not read content: " + resourcePath, cause);
        }
    }

    private static String requireMapId(String mapId) {
        if (mapId == null || !MAP_ID.matcher(mapId).matches()) {
            throw new ContentLoadException("Map id must be lowercase words joined by dashes: " + mapId);
        }
        return mapId;
    }

    private static MapDefinition checked(MapFileDto dto) {
        try {
            MapDefinition definition = new MapDefinition(
                    dto.id(),
                    dto.name(),
                    difficultyOf(dto.difficulty()),
                    startingBitsOf(dto.startingBits()),
                    dto.theme(),
                    dto.rows(),
                    propsOf(dto.props()));
            MapTrace.of(definition);
            return definition;
        } catch (IllegalArgumentException | InvalidMapException problem) {
            throw new ContentLoadException(problem.getMessage(), problem);
        }
    }

    private static Difficulty difficultyOf(String raw) {
        if (raw == null || raw.isBlank()) {
            return Difficulty.EASY;
        }
        return Difficulty.valueOf(raw.trim().toUpperCase());
    }

    private static int startingBitsOf(Integer raw) {
        return raw == null ? MapDefinition.DEFAULT_STARTING_BITS : raw;
    }

    private static List<PropPlacement> propsOf(List<PropFileDto> props) {
        if (props == null) {
            return List.of();
        }
        return props.stream()
                .map(prop -> new PropPlacement(prop.model(), new GridPosition(prop.x(), prop.y()), prop.quarterTurns()))
                .toList();
    }

    private static WaveDefinition toWaveDefinition(WaveFileDto dto) {
        List<WaveGroupDefinition> groups = dto.groups().stream()
                .map(group -> new WaveGroupDefinition(
                        group.enemyType(), group.count(), group.intervalTicks(), group.delayTicks()))
                .toList();
        return new WaveDefinition(dto.number(), groups);
    }
}
