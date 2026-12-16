package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import java.util.ArrayList;
import java.util.List;

/** Only the original waves and budget are comparable with the weekly leaderboard. */
public enum CampaignDifficulty {
    CLASSIC("Clásico", 100, 100, 100),
    HARD("Difícil", 90, 120, 76),
    EXPERT("Extremo", 80, 140, 63);

    public final String label;
    private final int budget;
    private final int population;
    private final int spacing;

    CampaignDifficulty(String label, int budget, int population, int spacing) {
        this.label = label;
        this.budget = budget;
        this.population = population;
        this.spacing = spacing;
    }

    public MapDefinition prepare(MapDefinition map) {
        if (this == CLASSIC) {
            return map;
        }
        int bits = Math.min(map.startingBits(), Math.max(70, map.startingBits() * budget / 100));
        return new MapDefinition(map.id(), map.name(), map.difficulty(), bits, map.theme(), map.rows(), map.props());
    }

    public List<WaveDefinition> prepare(List<WaveDefinition> source) {
        return this == CLASSIC ? source : source.stream().map(this::reinforce).toList();
    }

    private WaveDefinition reinforce(WaveDefinition wave) {
        int number = wave.number();
        int pace = Math.max(28, spacing - Math.max(0, number - 2) * 6);
        List<WaveGroupDefinition> groups = new ArrayList<>();
        for (WaveGroupDefinition group : wave.groups()) {
            int count = Math.round(group.count() * population / 100f);
            int interval = group.intervalTicks() == 0 ? 0 : Math.max(2, group.intervalTicks() * pace / 100);
            groups.add(new WaveGroupDefinition(group.enemyType(), count, interval, group.delayTicks() * pace / 100));
        }
        // Late assaults put armored beetles ahead of the pack instead of stretching its tail.
        if (number >= 5) {
            int extra = (number - 4) * (this == EXPERT ? 3 : 2);
            groups.add(new WaveGroupDefinition("trojy", extra, 4, 0));
            groups.add(new WaveGroupDefinition("phisher", extra, 5, 15));
        }
        return new WaveDefinition(number, groups);
    }
}
