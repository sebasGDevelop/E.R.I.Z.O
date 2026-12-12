package dev.erizo.firewall.infrastructure.remote;

import com.fasterxml.jackson.databind.JsonNode;
import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.LeaderboardRepository;
import dev.erizo.firewall.application.Page;
import dev.erizo.firewall.community.RankedEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads a level's rankings from the API. */
public final class HttpLeaderboardRepository implements LeaderboardRepository {

    private final ApiClient api;

    public HttpLeaderboardRepository(ApiClient api) {
        this.api = api;
    }

    @Override
    public LeaderboardPage page(LeaderboardQuery query) {
        JsonNode body = api.get(pathOf(query));
        List<RankedEntry> entries = new ArrayList<>();
        body.path("content").forEach(entry -> entries.add(CommunityJson.rankedEntry(entry)));
        Page<RankedEntry> page = new Page<>(entries, body.path("page").asInt(), body.path("size").asInt(),
                body.path("totalElements").asLong());
        JsonNode requester = body.path("requester");
        return new LeaderboardPage(page,
                requester.isObject() ? Optional.of(CommunityJson.rankedEntry(requester)) : Optional.empty());
    }

    private static String pathOf(LeaderboardQuery query) {
        StringBuilder path = new StringBuilder("leaderboards/")
                .append(WireFormat.of(query.period()))
                .append("/entries?map=").append(ApiClient.encoded(query.mapId()))
                .append("&page=").append(query.page().page())
                .append("&size=").append(query.page().size());
        query.group().ifPresent(group -> path.append("&group=").append(ApiClient.encoded(group)));
        query.requesterId().ifPresent(agent -> path.append("&agent=").append(ApiClient.encoded(agent)));
        return path.toString();
    }
}
