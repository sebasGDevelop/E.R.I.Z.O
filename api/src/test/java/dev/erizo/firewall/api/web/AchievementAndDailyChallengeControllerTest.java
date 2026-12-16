package dev.erizo.firewall.api.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.application.AchievementsUseCase;
import dev.erizo.firewall.application.GetDailyChallengeUseCase;
import dev.erizo.firewall.application.Page;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.community.Achievement;
import dev.erizo.firewall.community.DailyChallenge;
import dev.erizo.firewall.community.UnlockedAchievement;
import dev.erizo.firewall.community.WaveModifier;
import dev.erizo.firewall.shared.Seed;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import dev.erizo.firewall.api.security.JwtConfiguration;
import dev.erizo.firewall.api.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({AchievementController.class, DailyChallengeController.class})
@Import({SecurityConfig.class, JwtConfiguration.class})
class AchievementAndDailyChallengeControllerTest {

    private static final LocalDate DAY = LocalDate.parse("2026-12-07");

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AchievementsUseCase achievements;

    @MockitoBean
    private GetDailyChallengeUseCase dailyChallenges;

    @Test
    void catalog_listsEveryAchievementWithItsCondition() throws Exception {
        given(achievements.catalog(PageQuery.first())).willReturn(Page.of(Arrays.asList(Achievement.values()), PageQuery.first()));

        mvc.perform(get("/api/v1/achievements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("first-sprout"))
                .andExpect(jsonPath("$.content[0].condition").value("Finish your first match"));
    }

    @Test
    void unlocked_listsTheAgentsAchievements() throws Exception {
        UnlockedAchievement sprout = new UnlockedAchievement("agent-1", Achievement.FIRST_SPROUT,
                Instant.parse("2026-12-09T10:00:00Z"));
        given(achievements.unlockedBy(eq("agent-1"), eq(PageQuery.first())))
                .willReturn(Page.of(List.of(sprout), PageQuery.first()));

        mvc.perform(get("/api/v1/agents/agent-1/achievements").with(jwt().jwt(token -> token.subject("agent-1"))))
                .andExpect(jsonPath("$.content[0].achievementId").value("first-sprout"))
                .andExpect(jsonPath("$.content[0].unlockedAt").value("2026-12-09T10:00:00Z"));
    }

    @Test
    void challenge_returnsTheDaysLevelSeedAndModifier() throws Exception {
        given(dailyChallenges.challengeFor(DAY))
                .willReturn(new DailyChallenge(DAY, "root-cellar", new Seed(4815162342L), WaveModifier.SWARM_SEASON));

        mvc.perform(get("/api/v1/daily-challenges/2026-12-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seed").value(4815162342L))
                .andExpect(jsonPath("$.modifier.id").value("swarm-season"))
                .andExpect(jsonPath("$.modifier.scoreMultiplier").value(1.25));
    }

    @Test
    void unlocked_ofAnotherAgent_isForbidden() throws Exception {
        mvc.perform(get("/api/v1/agents/agent-1/achievements").with(jwt().jwt(token -> token.subject("agent-2"))))
                .andExpect(status().isForbidden());
    }
}