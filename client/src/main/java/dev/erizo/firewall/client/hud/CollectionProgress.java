package dev.erizo.firewall.client.hud;

import com.badlogic.gdx.Preferences;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.Tower;
import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.Queue;

/** Discoveries are local to a player, independent of the replay and its score. */
public final class CollectionProgress {

    private static final int TOTAL = FieldEntry.values().length;
    private final Preferences preferences;
    private final EnumSet<FieldEntry> found = EnumSet.noneOf(FieldEntry.class);
    private final Queue<FieldEntry> announcements = new ArrayDeque<>();

    public CollectionProgress(Preferences preferences) {
        this.preferences = preferences;
        for (FieldEntry entry : FieldEntry.values()) {
            if (entry.hint.isEmpty() || preferences.getBoolean(entry.name(), false)) {
                found.add(entry);
            }
        }
    }

    public boolean tutorialPending() {
        return !preferences.getBoolean("tutorialSeen", false);
    }

    public void setTutorialSeen(boolean seen) {
        preferences.putBoolean("tutorialSeen", seen);
        preferences.flush();
    }

    public boolean has(FieldEntry entry) {
        return found.contains(entry);
    }

    public int count() {
        return found.size();
    }

    public String portrait(FieldEntry entry) {
        return has(entry) ? entry.icon : entry.icon + ".locked";
    }

    public void clearAnnouncements() {
        announcements.clear();
    }

    public FieldEntry nextAnnouncement() {
        return announcements.poll();
    }

    public void observe(DefenseMatch match) {
        if (count() == TOTAL) {
            return;
        }
        int before = count();
        if (!has(FieldEntry.CUBIO) && !match.towers().isEmpty()) {
            unlock(FieldEntry.CUBIO);
        }
        if (!has(FieldEntry.CHUGUA) && match.wavesCleared() > 0) {
            unlock(FieldEntry.CHUGUA);
        }
        if (!has(FieldEntry.SHOT) && match.towers().stream().anyMatch(CollectionProgress::hasExtendedRange)) {
            unlock(FieldEntry.SHOT);
        }
        if (count() < TOTAL) {
            // A wasp can be eliminated in its spawn tick. Include resolved enemies too.
            for (Enemy enemy : match.enemies()) {
                unlock(FieldEntry.of(enemy.kind()));
                if (enemy.isSwarmMember()) {
                    unlock(FieldEntry.NEST);
                }
            }
        }
        if (count() != before) {
            preferences.flush();
        }
    }

    private static boolean hasExtendedRange(Tower tower) {
        return tower.rangeTiles() > tower.kind().stats().rangeTiles();
    }

    private void unlock(FieldEntry entry) {
        if (found.add(entry)) {
            preferences.putBoolean(entry.name(), true);
            announcements.add(entry);
        }
    }
}
