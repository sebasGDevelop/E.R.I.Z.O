package dev.erizo.firewall.infrastructure.remote;

import static dev.erizo.firewall.infrastructure.remote.ApiStub.json;
import static dev.erizo.firewall.infrastructure.remote.ApiStub.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.InvalidMapException;
import dev.erizo.firewall.shared.GridPosition;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class HttpContentSourcesTest {

    private static final String ROWS = """
            ["############","S..........N","BBBBBBBBBBBB","############",
             "############","############","############","############"]""";
    private static final String NO_SPOTS = """
            ["############","S..........N","############","############",
             "############","############","############","############"]""";

    private final ApiStub api = new ApiStub();

    private static String map(String id, String rows) {
        return """
                {"id":"%s","name":"Root Cellar","difficulty":"medium","startingBits":120,"theme":"cellar",
                 "rows":%s,"props":[{"model":"prop.seed-sack","x":0,"y":0,"quarterTurns":3}]}
                """.formatted(id, rows);
    }

    private static String levels(String... ids) {
        StringBuilder content = new StringBuilder();
        for (String id : ids) {
            content.append(content.isEmpty() ? "" : ",").append("{\"id\":\"").append(id).append("\"}");
        }
        return "{\"content\":[" + content + "],\"page\":0,\"size\":100,\"totalElements\":" + ids.length
                + ",\"totalPages\":1}";
    }

    @AfterEach
    void stop() throws IOException {
        api.close();
    }

    @Test
    void map_readsEveryFieldOfTheServedLevel() {
        api.answer("maps/root-cellar", map("root-cellar", ROWS));

        MapDefinition map = new HttpMapSource(api.client()).map("root-cellar");

        assertThat(map).isEqualTo(new MapDefinition("root-cellar", "Root Cellar", Difficulty.MEDIUM, 120, "cellar",
                List.of("############", "S..........N", "BBBBBBBBBBBB", "############",
                        "############", "############", "############", "############"),
                List.of(new PropPlacement("prop.seed-sack", new GridPosition(0, 0), 3))));
    }

    @Test
    void map_servedWithoutBuildSpots_isRejectedByTheGameRules() {
        api.answer("maps/root-cellar", map("root-cellar", NO_SPOTS));

        assertThatThrownBy(() -> new HttpMapSource(api.client()).map("root-cellar"))
                .isInstanceOf(InvalidMapException.class)
                .hasMessageContaining("no build spots");
    }

    @Test
    void map_unknownToTheApi_isAnUnknownMap() {
        assertThatThrownBy(() -> new HttpMapSource(api.client()).map("sunflower-field"))
                .isInstanceOf(UnknownMapException.class);
    }

    @Test
    void maps_skipsAServedLevelThatBreaksTheRules() {
        api.answer("maps", levels("root-cellar", "broken-cellar"))
                .answer("maps/root-cellar", map("root-cellar", ROWS))
                .answer("maps/broken-cellar", map("broken-cellar", NO_SPOTS));

        assertThat(new HttpMapSource(api.client()).maps()).extracting(MapDefinition::id).containsExactly("root-cellar");
    }

    @Test
    void maps_serverFailing_isUnavailable() {
        api.answer("maps", problem(503, "internal-error", "down"));

        assertThatThrownBy(() -> new HttpMapSource(api.client()).maps()).isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void maps_nothingListening_isUnavailable() {
        ApiClient nowhere = new ApiClient("http://127.0.0.1:9/api/v1");

        assertThatThrownBy(() -> new HttpMapSource(nowhere).maps()).isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void maps_answerThatIsNotJson_isUnavailable() {
        api.answer("maps", json(200, "<html>proxy login</html>"));

        assertThatThrownBy(() -> new HttpMapSource(api.client()).maps()).isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void loadWaves_readsTheWavesInOrder() {
        api.answer("maps/root-cellar/waves", """
                {"content":[
                  {"number":2,"groups":[{"enemyType":"trojy","count":1,"intervalTicks":0,"delayTicks":5}]},
                  {"number":1,"groups":[{"enemyType":"wormy","count":6,"intervalTicks":20,"delayTicks":0}]}],
                 "page":0,"size":100,"totalElements":2,"totalPages":1}
                """);

        List<WaveDefinition> waves = new HttpWaveSource(api.client()).loadWaves("root-cellar");

        assertThat(waves).containsExactly(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 6, 20, 0))),
                new WaveDefinition(2, List.of(new WaveGroupDefinition("trojy", 1, 0, 5))));
    }

    @Test
    void loadWaves_asksForLargePagesOfTheLevel() {
        api.answer("maps/root-cellar/waves", "{\"content\":[],\"totalPages\":0}");

        new HttpWaveSource(api.client()).loadWaves("root-cellar");

        assertThat(api.takeRequest().getPath()).isEqualTo("/api/v1/maps/root-cellar/waves?page=0&size=100");
    }

    @Test
    void loadWaves_unknownLevel_isAnUnknownMap() {
        assertThatThrownBy(() -> new HttpWaveSource(api.client()).loadWaves("sunflower-field"))
                .isInstanceOf(UnknownMapException.class);
    }

    @Test
    void map_answerThatNeverComes_isUnavailable() {
        api.silent("maps/root-cellar");

        assertThatThrownBy(() -> new HttpMapSource(api.impatientClient()).map("root-cellar"))
                .isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void maps_answerThatNeverComes_isUnavailable() {
        api.silent("maps");

        assertThatThrownBy(() -> new HttpMapSource(api.impatientClient()).maps())
                .isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void loadWaves_answerThatNeverComes_isUnavailable() {
        api.silent("maps/root-cellar/waves");

        assertThatThrownBy(() -> new HttpWaveSource(api.impatientClient()).loadWaves("root-cellar"))
                .isInstanceOf(ApiUnavailableException.class);
    }}
