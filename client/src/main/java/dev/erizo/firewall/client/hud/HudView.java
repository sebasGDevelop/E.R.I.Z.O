package dev.erizo.firewall.client.hud;

import java.util.List;

/** A passive HUD that shows the match status and the tower shop. */
public interface HudView {

    /** Shows bits, node integrity, wave progress, build time and the next wave preview. */
    void showStatus(HudSnapshot snapshot);

    /** Shows the tower shop, disabling the towers the player cannot afford. */
    void showShop(List<ShopEntry> entries);
}
