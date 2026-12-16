package dev.erizo.firewall.defense;

import java.util.List;

/** A random source that repeats a fixed list of values, each kept below the requested bound. */
final class FixedRandomSource implements RandomSource {

    private final List<Integer> values;
    private int next;

    FixedRandomSource(Integer... values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("At least one value is required");
        }
        this.values = List.of(values);
        this.next = 0;
    }

    @Override
    public int nextInt(int bound) {
        int value = values.get(next % values.size());
        next++;
        return Math.floorMod(value, bound);
    }
}
