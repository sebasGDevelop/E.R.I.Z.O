package dev.erizo.firewall.api.web;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.application.AchievementsUseCase;
import dev.erizo.firewall.application.DeleteDraftMatchUseCase;
import dev.erizo.firewall.application.GetContentUseCase;
import dev.erizo.firewall.application.GetDailyChallengeUseCase;
import dev.erizo.firewall.application.GetLeaderboardPageUseCase;
import dev.erizo.firewall.application.GetMatchUseCase;
import dev.erizo.firewall.application.GetProfileUseCase;
import dev.erizo.firewall.application.RecordHeartbeatUseCase;
import dev.erizo.firewall.application.RegisterAgentUseCase;
import dev.erizo.firewall.application.SubmitMatchUseCase;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import dev.erizo.firewall.api.security.JwtConfiguration;
import dev.erizo.firewall.api.security.SecurityConfig;
import dev.erizo.firewall.api.security.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.yaml.snakeyaml.Yaml;

@WebMvcTest
@Import({SecurityConfig.class, JwtConfiguration.class})
class ContractCoverageTest {

    private static final String BASE_PATH = "/api/v1";
    private static final Set<String> HTTP_METHODS = Set.of("get", "post", "put", "patch", "delete");

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @MockitoBean
    private RegisterAgentUseCase registerAgent;
    @MockitoBean
    private GetProfileUseCase profiles;
    @MockitoBean
    private RecordHeartbeatUseCase heartbeats;
    @MockitoBean
    private AchievementsUseCase achievements;
    @MockitoBean
    private GetContentUseCase content;
    @MockitoBean
    private GetDailyChallengeUseCase dailyChallenges;
    @MockitoBean
    private SubmitMatchUseCase submitMatch;
    @MockitoBean
    private GetMatchUseCase getMatch;
    @MockitoBean
    private DeleteDraftMatchUseCase deleteDraftMatch;
    @MockitoBean
    private GetLeaderboardPageUseCase leaderboards;
    @MockitoBean
    private SessionService sessions;

    @SuppressWarnings("unchecked")
    private static Set<String> contractOperations() throws IOException {
        try (InputStream contract = ContractCoverageTest.class.getResourceAsStream("/openapi.yaml")) {
            Map<String, Object> document = new Yaml().load(contract);
            Map<String, Map<String, Object>> paths = (Map<String, Map<String, Object>>) document.get("paths");
            return paths.entrySet().stream()
                    .flatMap(path -> path.getValue().keySet().stream()
                            .filter(HTTP_METHODS::contains)
                            .map(method -> method.toUpperCase(Locale.ROOT) + " " + BASE_PATH + path.getKey()))
                    .collect(Collectors.toSet());
        }
    }

    private Set<String> handledOperations() {
        return handlerMapping.getHandlerMethods().keySet().stream()
                .flatMap(ContractCoverageTest::operationsOf)
                .filter(operation -> operation.contains(BASE_PATH))
                .collect(Collectors.toSet());
    }

    private static java.util.stream.Stream<String> operationsOf(RequestMappingInfo mapping) {
        List<String> methods = mapping.getMethodsCondition().getMethods().stream().map(Enum::name).toList();
        return mapping.getPathPatternsCondition().getPatternValues().stream()
                .flatMap(path -> methods.stream().map(method -> method + " " + path));
    }

    @Test
    void everyContractOperationHasAHandlerAndNoHandlerIsOutsideTheContract() throws IOException {
        assertThat(handledOperations()).containsExactlyInAnyOrderElementsOf(contractOperations());
    }
}
