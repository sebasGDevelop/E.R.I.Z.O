package dev.erizo.firewall.infrastructure.content;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** The on-disk shape of a prop placement on a level. */
@JsonIgnoreProperties(ignoreUnknown = true)
record PropFileDto(
        @JsonProperty("model") String model,
        @JsonProperty("x") int x,
        @JsonProperty("y") int y,
        @JsonProperty("quarterTurns") int quarterTurns) {
}
