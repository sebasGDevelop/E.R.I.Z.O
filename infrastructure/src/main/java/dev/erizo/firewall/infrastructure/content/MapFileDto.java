package dev.erizo.firewall.infrastructure.content;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** The on-disk shape of a map file; fields this version does not know yet are ignored. */
@JsonIgnoreProperties(ignoreUnknown = true)
record MapFileDto(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("difficulty") String difficulty,
        @JsonProperty("startingBits") Integer startingBits,
        @JsonProperty("theme") String theme,
        @JsonProperty("rows") List<String> rows,
        @JsonProperty("props") List<PropFileDto> props) {
}
