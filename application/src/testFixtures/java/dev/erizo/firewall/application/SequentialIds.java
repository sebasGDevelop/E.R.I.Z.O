package dev.erizo.firewall.application;

/** Ids id-1, id-2 and so on, for tests. */
public final class SequentialIds implements IdGenerator {

    private int last;

    @Override
    public String next() {
        last++;
        return "id-" + last;
    }
}