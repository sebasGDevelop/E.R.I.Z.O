package dev.erizo.firewall.infrastructure.content;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The on-disk shape of a training agent: the final tallies of the match it played. */
record TrainingAgentFileDto(
        @JsonProperty("agentName") String agentName,
        @JsonProperty("wavesCleared") int wavesCleared,
        @JsonProperty("nodeIntegrity") int nodeIntegrity,
        @JsonProperty("bitsLeft") int bitsLeft,
        @JsonProperty("missionsCompleted") int missionsCompleted,
        @JsonProperty("towersSold") int towersSold) {
}
