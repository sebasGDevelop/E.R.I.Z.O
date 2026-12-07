package dev.erizo.firewall.application;

/** Hands out new unique ids for agents and matches. */
public interface IdGenerator {

    /** A new id that has not been handed out before. */
    String next();
}