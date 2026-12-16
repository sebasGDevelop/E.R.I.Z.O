package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.security.SessionService;
import dev.erizo.firewall.api.web.dto.RefreshRequestDto;
import dev.erizo.firewall.api.web.dto.SessionRequestDto;
import dev.erizo.firewall.api.web.dto.TokenPairDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Logs agents in and renews their access tokens. */
@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {

    private final SessionService sessions;

    public SessionController(SessionService sessions) {
        this.sessions = sessions;
    }

    /** Trades an alias and password for a token pair. */
    @PostMapping
    public ResponseEntity<TokenPairDto> login(@RequestBody SessionRequestDto request) {
        return created(TokenPairDto.from(sessions.login(request.alias(), request.password())));
    }

    /** Trades a refresh token for a new token pair. */
    @PostMapping("/refresh")
    public ResponseEntity<TokenPairDto> refresh(@RequestBody RefreshRequestDto request) {
        return created(TokenPairDto.from(sessions.refresh(request.refreshToken())));
    }

    private static ResponseEntity<TokenPairDto> created(TokenPairDto tokens) {
        return ResponseEntity.status(HttpStatus.CREATED).header("Cache-Control", "no-store").body(tokens);
    }
}
