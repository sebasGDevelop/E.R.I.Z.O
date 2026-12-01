package dev.erizo.firewall.client.text;

import dev.erizo.firewall.defense.MatchResult;
import java.util.ArrayList;
import java.util.List;

/** A passive text view that collects the lines it is given, for debugging. */
public final class TextDebugView implements MatchView {

    private final List<String> lines = new ArrayList<>();

    @Override
    public void showMap(List<String> mapRows) {
        lines.add("MAP");
        lines.addAll(mapRows);
    }

    @Override
    public void showResult(MatchResult result) {
        lines.add("RESULT waves=" + result.wavesCleared()
                + " node=" + result.nodeIntegrity()
                + " bits=" + result.bits()
                + " score=" + result.score());
    }

    /** The lines rendered so far, in order. */
    public List<String> lines() {
        return List.copyOf(lines);
    }
}
