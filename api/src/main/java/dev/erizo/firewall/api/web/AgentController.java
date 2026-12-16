package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.security.OwnershipGuard;
import dev.erizo.firewall.api.security.SessionService;
import dev.erizo.firewall.api.web.dto.AgentDto;
import dev.erizo.firewall.api.web.dto.AgentRegistrationDto;
import dev.erizo.firewall.api.web.dto.ProfileDto;
import dev.erizo.firewall.application.GetProfileUseCase;
import dev.erizo.firewall.application.RecordHeartbeatUseCase;
import dev.erizo.firewall.application.RegisterAgentUseCase;
import dev.erizo.firewall.community.AgentProfile;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Registers agents and serves their profile and heartbeats. */
@RestController
@RequestMapping("/api/v1/agents")
public class AgentController {

    private final RegisterAgentUseCase registerAgent;
    private final GetProfileUseCase profiles;
    private final RecordHeartbeatUseCase heartbeats;
    private final SessionService sessions;

    public AgentController(RegisterAgentUseCase registerAgent, GetProfileUseCase profiles,
            RecordHeartbeatUseCase heartbeats, SessionService sessions) {
        this.registerAgent = registerAgent;
        this.sessions = sessions;
        this.profiles = profiles;
        this.heartbeats = heartbeats;
    }

    /** Registers an agent with its password and points to it. */
    @PostMapping
    public ResponseEntity<AgentDto> register(@RequestBody AgentRegistrationDto registration) {
        SessionService.requireValidPassword(registration.password());
        AgentProfile agent = registerAgent.register(registration.alias(), registration.group());
        sessions.storePassword(agent.id(), agent.alias(), registration.password());
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{agentId}").buildAndExpand(agent.id()).toUri();
        return ResponseEntity.created(location).body(AgentDto.from(agent));
    }

    /** Reads an agent. */
    @GetMapping("/{agentId}")
    public AgentDto agent(@PathVariable String agentId) {
        return AgentDto.from(profiles.agent(agentId));
    }

    /** Reads an agent's profile. */
    @GetMapping("/{agentId}/profile")
    public ProfileDto profile(@PathVariable String agentId, @AuthenticationPrincipal Jwt token) {
        OwnershipGuard.requireOwner(token, agentId);
        return ProfileDto.from(profiles.profile(agentId));
    }

    /** Records that the agent is playing. */
    @PostMapping("/{agentId}/heartbeats")
    public ResponseEntity<Void> heartbeat(@PathVariable String agentId, @AuthenticationPrincipal Jwt token) {
        OwnershipGuard.requireOwner(token, agentId);
        heartbeats.record(agentId);
        return ResponseEntity.noContent().build();
    }
}
