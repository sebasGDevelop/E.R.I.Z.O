package dev.erizo.firewall.client.screen;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Moves the player along Headquarters, Map select, Defense, Agent report and Leaderboard. */
public final class ScreenFlow {

    private static final Map<ScreenId, ScreenId> NEXT = new EnumMap<>(Map.of(
            ScreenId.HEADQUARTERS, ScreenId.MAP_SELECT,
            ScreenId.MAP_SELECT, ScreenId.DEFENSE,
            ScreenId.DEFENSE, ScreenId.AGENT_REPORT,
            ScreenId.AGENT_REPORT, ScreenId.LEADERBOARD,
            ScreenId.LEADERBOARD, ScreenId.HEADQUARTERS));

    private final Consumer<ScreenId> onChange;
    private ScreenId current = ScreenId.HEADQUARTERS;

    public ScreenFlow(Consumer<ScreenId> onChange) {
        this.onChange = onChange;
    }

    /** Moves to the next screen of the flow and announces it. */
    public void advance() {
        moveTo(NEXT.get(current));
    }

    public void openCampaign() {
        moveTo(ScreenId.MAP_SELECT);
    }

    public void replay() {
        moveTo(ScreenId.DEFENSE);
    }

    /** Goes straight back to Headquarters from any screen. */
    public void returnToHeadquarters() {
        moveTo(ScreenId.HEADQUARTERS);
    }

    public ScreenId current() {
        return current;
    }

    private void moveTo(ScreenId target) {
        current = target;
        onChange.accept(target);
    }
}
