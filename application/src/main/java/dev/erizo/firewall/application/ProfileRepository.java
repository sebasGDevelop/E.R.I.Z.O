package dev.erizo.firewall.application;

import dev.erizo.firewall.community.Profile;

/** Where the game reads an agent's profile. */
public interface ProfileRepository {

    /** The agent's profile, rejecting an unknown agent. */
    Profile profile(String agentId);
}
