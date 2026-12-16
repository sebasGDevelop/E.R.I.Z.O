package dev.erizo.firewall.api.config;

import dev.erizo.firewall.application.AchievementsUseCase;
import dev.erizo.firewall.application.AgentProfileRepository;
import dev.erizo.firewall.application.DeleteDraftMatchUseCase;
import dev.erizo.firewall.application.GetContentUseCase;
import dev.erizo.firewall.application.GetDailyChallengeUseCase;
import dev.erizo.firewall.application.GetLeaderboardPageUseCase;
import dev.erizo.firewall.application.GetMatchUseCase;
import dev.erizo.firewall.application.GetProfileUseCase;
import dev.erizo.firewall.application.IdGenerator;
import dev.erizo.firewall.application.MatchRecordRepository;
import dev.erizo.firewall.application.MatchValidator;
import dev.erizo.firewall.application.PlaytimeRepository;
import dev.erizo.firewall.application.RecordHeartbeatUseCase;
import dev.erizo.firewall.application.RegisterAgentUseCase;
import dev.erizo.firewall.application.SubmitMatchUseCase;
import dev.erizo.firewall.application.TrainingAgentRepository;
import dev.erizo.firewall.application.UnlockedAchievementRepository;
import dev.erizo.firewall.community.DailyChallengeProvider;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveSource;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Builds the use cases the controllers call from the ports the adapters provide. */
@Configuration
public class UseCaseConfiguration {

    @Bean
    RegisterAgentUseCase registerAgent(AgentProfileRepository agents, IdGenerator ids, Clock clock) {
        return new RegisterAgentUseCase(agents, ids, clock);
    }

    @Bean
    GetProfileUseCase getProfile(AgentProfileRepository agents, MatchRecordRepository matches,
            PlaytimeRepository playtimes, Clock clock) {
        return new GetProfileUseCase(agents, matches, playtimes, clock);
    }

    @Bean
    AchievementsUseCase achievements(GetProfileUseCase profiles, UnlockedAchievementRepository unlocked, Clock clock) {
        return new AchievementsUseCase(profiles, unlocked, clock);
    }

    @Bean
    RecordHeartbeatUseCase recordHeartbeat(GetProfileUseCase profiles, PlaytimeRepository playtimes,
            AchievementsUseCase achievements, Clock clock) {
        return new RecordHeartbeatUseCase(profiles, playtimes, achievements, clock);
    }

    @Bean
    GetContentUseCase getContent(MapSource maps, WaveSource waves) {
        return new GetContentUseCase(maps, waves);
    }

    @Bean
    GetDailyChallengeUseCase getDailyChallenge(DailyChallengeProvider provider, MapSource maps, Clock clock) {
        return new GetDailyChallengeUseCase(provider, maps, clock);
    }

    @Bean
    SubmitMatchUseCase submitMatch(MatchRecordRepository matches, GetProfileUseCase profiles, MapSource maps,
            WaveSource waves, GetDailyChallengeUseCase dailyChallenges, AchievementsUseCase achievements,
            MatchValidator validator, IdGenerator ids, Clock clock) {
        return new SubmitMatchUseCase(matches, profiles, maps, waves, dailyChallenges, achievements, validator, ids,
                clock);
    }

    @Bean
    GetMatchUseCase getMatch(MatchRecordRepository matches) {
        return new GetMatchUseCase(matches);
    }

    @Bean
    DeleteDraftMatchUseCase deleteDraftMatch(GetMatchUseCase find, MatchRecordRepository matches) {
        return new DeleteDraftMatchUseCase(find, matches);
    }

    @Bean
    GetLeaderboardPageUseCase getLeaderboardPage(MatchRecordRepository matches, AgentProfileRepository agents,
            TrainingAgentRepository trainingAgents, GetProfileUseCase profiles, MapSource maps, Clock clock) {
        return new GetLeaderboardPageUseCase(matches, agents, trainingAgents, profiles, maps, clock);
    }
}
