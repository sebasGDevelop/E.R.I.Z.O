package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.content.WaveGroupDefinition;

/** A wave group as the wave table stores it. */
record GroupRow(String enemyType, int count, int intervalTicks, int delayTicks) {

    static GroupRow from(WaveGroupDefinition group) {
        return new GroupRow(group.enemyType(), group.count(), group.intervalTicks(), group.delayTicks());
    }

    WaveGroupDefinition toDefinition() {
        return new WaveGroupDefinition(enemyType, count, intervalTicks, delayTicks);
    }
}
