package dev.erizo.firewall.infrastructure.content;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.content.WaveSource;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

/** Loads wave content from JSON classpath resources. */
public final class JsonContentSource implements WaveSource {

    private final ObjectMapper objectMapper;
    private final String wavesPath;

    public JsonContentSource(String wavesPath) {
        this.objectMapper = new ObjectMapper();
        this.wavesPath = wavesPath;
    }

    @Override
    public List<WaveDefinition> loadWaves() {
        List<WaveFileDto> dtos = readList(wavesPath, new TypeReference<List<WaveFileDto>>() {});
        return dtos.stream()
                .sorted(Comparator.comparingInt(WaveFileDto::number))
                .map(JsonContentSource::toWaveDefinition)
                .toList();
    }

    private <T> List<T> readList(String resourcePath, TypeReference<List<T>> type) {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new ContentLoadException("Content resource not found: " + resourcePath);
            }
            return objectMapper.readValue(stream, type);
        } catch (java.io.IOException cause) {
            throw new ContentLoadException("Could not read content: " + resourcePath, cause);
        }
    }

    private static WaveDefinition toWaveDefinition(WaveFileDto dto) {
        List<WaveGroupDefinition> groups = dto.groups().stream()
                .map(group -> new WaveGroupDefinition(
                        group.enemyType(), group.count(), group.intervalTicks(), group.delayTicks()))
                .toList();
        return new WaveDefinition(dto.number(), groups);
    }
}
