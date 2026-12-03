package dev.erizo.firewall.application;

import dev.erizo.firewall.content.Difficulty;

/** A level as the map select screen needs it: its id, name, difficulty and how many waves it has. */
public record LevelSummary(String id, String name, Difficulty difficulty, int waveCount) {
}
