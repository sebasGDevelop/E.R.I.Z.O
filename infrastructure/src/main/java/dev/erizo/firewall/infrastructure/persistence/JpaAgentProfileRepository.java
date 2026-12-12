package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.application.AgentProfileRepository;
import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.AliasTakenException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;

/** Stores agents in the database; the unique alias column settles two agents registering the same alias at once. */
public final class JpaAgentProfileRepository implements AgentProfileRepository {

    private final AgentRows rows;

    JpaAgentProfileRepository(AgentRows rows) {
        this.rows = rows;
    }

    @Override
    public void save(AgentProfile agent) {
        try {
            rows.saveAndFlush(AgentEntity.from(agent));
        } catch (DataIntegrityViolationException clash) {
            if (breaksAliasKey(clash)) {
                throw new AliasTakenException("Alias already taken: " + agent.alias());
            }
            throw clash;
        }
    }

    private static boolean breaksAliasKey(DataIntegrityViolationException clash) {
        String cause = String.valueOf(clash.getMostSpecificCause().getMessage());
        return cause.toLowerCase(Locale.ROOT).contains(AgentEntity.ALIAS_CONSTRAINT);
    }

    @Override
    public Optional<AgentProfile> findById(String agentId) {
        return rows.findById(agentId).map(AgentEntity::toProfile);
    }

    @Override
    public boolean existsByAlias(String alias) {
        return rows.existsByAliasKey(alias.toLowerCase(Locale.ROOT));
    }

    @Override
    public List<AgentProfile> findAllById(Collection<String> agentIds) {
        return rows.findAllById(agentIds).stream().map(AgentEntity::toProfile).toList();
    }
}