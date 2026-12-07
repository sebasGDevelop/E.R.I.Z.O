package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.content.PropPlacement;

/** A scenery prop on a level. */
public record PropDto(String model, int x, int y, int quarterTurns) {

    /** The prop's model, tile and turn. */
    public static PropDto from(PropPlacement prop) {
        return new PropDto(prop.modelId(), prop.position().x(), prop.position().y(), prop.quarterTurns());
    }
}