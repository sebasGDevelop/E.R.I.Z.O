package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.MapDefinition;
import java.util.List;

/** The Release 1 map, Treehouse Grove: a winding cable from the spawn to the Central Node. */
public final class ReleaseOneMap {

    public static final String ID = "treehouse-grove";
    public static final String NAME = "Treehouse Grove";

    private static final MapDefinition DEFINITION = new MapDefinition(ID, NAME, List.of(
            "#BBBBBB##BB#",
            "S....BBBBBB#",
            "#BBB.BBB...B",
            "##BB.BBB.B.B",
            "##BB.BBB.B.B",
            "#BBB.....B.B",
            "#BBBBBBBBB.N",
            "####BBBB####"));

    private ReleaseOneMap() {
    }

    /** The map's tile grid. */
    public static MapLayout layout() {
        return MapTrace.of(DEFINITION).layout();
    }

    /** The path enemies walk, traced along the cable tiles from the spawn to the node. */
    public static EnemyPath path() {
        return MapTrace.of(DEFINITION).path();
    }
}
