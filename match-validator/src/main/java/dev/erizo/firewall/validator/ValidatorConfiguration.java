package dev.erizo.firewall.validator;

import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Replays matches on the levels and waves bundled with the game's content files. */
@Configuration
public class ValidatorConfiguration {

    @Bean
    ReplayService replayService() {
        JsonContentSource content = new JsonContentSource();
        return new ReplayService(content, content);
    }
}
