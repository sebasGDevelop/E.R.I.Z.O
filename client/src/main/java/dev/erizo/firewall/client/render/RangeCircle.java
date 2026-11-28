package dev.erizo.firewall.client.render;

import java.util.ArrayList;
import java.util.List;

/** The outline of a tower's range on the ground, as evenly spaced points around its tile. */
public final class RangeCircle {

    private RangeCircle() {
    }

    /** The given number of points on a ground circle of the given radius around the center. */
    public static List<WorldPoint> outline(WorldPoint center, double radius, int segments) {
        List<WorldPoint> points = new ArrayList<>(segments);
        for (int i = 0; i < segments; i++) {
            double angle = 2.0 * Math.PI * i / segments;
            points.add(new WorldPoint(
                    center.x() + (float) (radius * Math.cos(angle)),
                    center.y(),
                    center.z() + (float) (radius * Math.sin(angle))));
        }
        return List.copyOf(points);
    }
}
