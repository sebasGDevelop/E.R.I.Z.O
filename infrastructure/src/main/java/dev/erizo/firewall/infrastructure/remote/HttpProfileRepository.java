package dev.erizo.firewall.infrastructure.remote;

import dev.erizo.firewall.application.ProfileRepository;
import dev.erizo.firewall.community.Profile;
import dev.erizo.firewall.community.UnknownAgentException;

/** Reads an agent's profile from the API. */
public final class HttpProfileRepository implements ProfileRepository {

    private final ApiClient api;

    public HttpProfileRepository(ApiClient api) {
        this.api = api;
    }

    @Override
    public Profile profile(String agentId) {
        try {
            return CommunityJson.profile(api.get("agents/" + ApiClient.encoded(agentId) + "/profile"));
        } catch (ApiProblemException refused) {
            if (refused.status() == 404) {
                throw new UnknownAgentException("Unknown agent: " + agentId);
            }
            throw refused;
        }
    }
}
