package dev.erizo.firewall.client.hud;

/** A passive HUD that shows the match status. */
public interface HudView {

    /** Shows bits, node integrity, wave progress, build time and the next wave preview. */
    void showStatus(HudSnapshot snapshot);
}
