package dev.erizo.firewall.api.config;

import dev.erizo.firewall.infrastructure.persistence.PersistenceConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Plugs the database adapters and the content seeding into the API. */
@Configuration
@Import(PersistenceConfiguration.class)
public class PersistenceWiring {
}
