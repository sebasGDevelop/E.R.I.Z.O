package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.community.WaveModifier;

/** The wave modifier of a daily challenge. */
public record WaveModifierDto(String id, String title, double scoreMultiplier) {

    /** The modifier's id, title and score factor. */
    public static WaveModifierDto from(WaveModifier modifier) {
        return new WaveModifierDto(WireNames.of(modifier), modifier.title(), modifier.scoreMultiplier());
    }
}