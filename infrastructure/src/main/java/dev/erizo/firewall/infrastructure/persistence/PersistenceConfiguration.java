package dev.erizo.firewall.infrastructure.persistence;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Wires the database adapters for the community and content ports and seeds content before requests arrive. */
@Configuration
@EntityScan(basePackageClasses = PersistenceConfiguration.class)
@EnableJpaRepositories(basePackageClasses = PersistenceConfiguration.class)
public class PersistenceConfiguration {

    @Bean
    JpaAgentProfileRepository agentProfileRepository(AgentRows rows) {
        return new JpaAgentProfileRepository(rows);
    }

    @Bean
    JpaMatchRecordRepository matchRecordRepository(MatchRows rows) {
        return new JpaMatchRecordRepository(rows);
    }

    @Bean
    JpaPlaytimeRepository playtimeRepository(PlaytimeRows rows) {
        return new JpaPlaytimeRepository(rows);
    }

    @Bean
    JpaUnlockedAchievementRepository unlockedAchievementRepository(UnlockedAchievementRows rows) {
        return new JpaUnlockedAchievementRepository(rows);
    }

    @Bean
    JpaContentSource contentSource(MapRows maps, WaveRows waves, TrainingAgentRows trainingAgents) {
        return new JpaContentSource(maps, waves, trainingAgents);
    }

    @Bean
    ContentSeeder contentSeeder(@Value("${erizo.content.root:content}") String root,
            MapRows maps, WaveRows waves, TrainingAgentRows trainingAgents) {
        return new ContentSeeder(root, maps, waves, trainingAgents);
    }

    @Bean
    SmartInitializingSingleton seedContentOnStart(ContentSeeder seeder) {
        return seeder::seed;
    }
}
