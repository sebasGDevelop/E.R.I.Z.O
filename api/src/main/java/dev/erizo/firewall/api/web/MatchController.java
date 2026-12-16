package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.security.OwnershipGuard;
import dev.erizo.firewall.api.web.dto.MatchDto;
import dev.erizo.firewall.api.web.dto.MatchSubmissionDto;
import dev.erizo.firewall.application.DeleteDraftMatchUseCase;
import dev.erizo.firewall.application.GetMatchUseCase;
import dev.erizo.firewall.application.SubmitMatchUseCase;
import dev.erizo.firewall.community.MatchRecord;
import java.net.URI;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Takes finished matches, serves them and withdraws drafts. */
@RestController
@RequestMapping("/api/v1/matches")
public class MatchController {

    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 64;

    private final SubmitMatchUseCase submitMatch;
    private final GetMatchUseCase getMatch;
    private final DeleteDraftMatchUseCase deleteDraftMatch;

    public MatchController(
            SubmitMatchUseCase submitMatch, GetMatchUseCase getMatch, DeleteDraftMatchUseCase deleteDraftMatch) {
        this.submitMatch = submitMatch;
        this.getMatch = getMatch;
        this.deleteDraftMatch = deleteDraftMatch;
    }

    /** Stores a finished match and points to it. */
    @PostMapping
    public ResponseEntity<MatchDto> submit(@RequestBody MatchSubmissionDto submission,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal Jwt token) {
        OwnershipGuard.requireOwner(token, submission.agentId());
        MatchRecord match = submitMatch.submit(submission.toSubmission(), keyOf(idempotencyKey));
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{matchId}").buildAndExpand(match.id()).toUri();
        return ResponseEntity.created(location).body(MatchDto.from(match));
    }

    /** Reads a match. */
    @GetMapping("/{matchId}")
    public MatchDto match(@PathVariable String matchId, @AuthenticationPrincipal Jwt token) {
        return MatchDto.from(ownMatch(matchId, token));
    }

    /** Withdraws a match still pending validation. */
    @DeleteMapping("/{matchId}")
    public ResponseEntity<Void> delete(@PathVariable String matchId, @AuthenticationPrincipal Jwt token) {
        ownMatch(matchId, token);
        deleteDraftMatch.delete(matchId);
        return ResponseEntity.noContent().build();
    }

    private MatchRecord ownMatch(String matchId, Jwt token) {
        MatchRecord match = getMatch.find(matchId);
        OwnershipGuard.requireOwner(token, match.agentId());
        return match;
    }

    private static Optional<String> keyOf(String idempotencyKey) {
        Optional<String> key = Optional.ofNullable(idempotencyKey).filter(value -> !value.isBlank());
        if (key.filter(value -> value.length() > MAX_IDEMPOTENCY_KEY_LENGTH).isPresent()) {
            throw new IllegalArgumentException("Idempotency-Key holds at most " + MAX_IDEMPOTENCY_KEY_LENGTH + " characters");
        }
        return key;
    }
}
