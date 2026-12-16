package dev.erizo.firewall.api.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

/** Stores agent passwords, logs agents in and trades single-use refresh tokens for new token pairs. */
public class SessionService {

    public static final Duration ACCESS_TOKEN_LIFETIME = Duration.ofMinutes(15);
    public static final Duration REFRESH_TOKEN_LIFETIME = Duration.ofDays(7);
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 64;
    private static final int REFRESH_TOKEN_BYTES = 32;
    private static final String REJECTED_LOGIN = "Unknown alias or wrong password";
    private static final String REJECTED_REFRESH = "The refresh token is unknown, expired or already used";

    private final CredentialRows credentials;
    private final RefreshTokenRows refreshTokens;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final String unknownAliasHash;

    public SessionService(CredentialRows credentials, RefreshTokenRows refreshTokens, PasswordEncoder passwords,
            JwtEncoder jwtEncoder, Clock clock) {
        this.credentials = credentials;
        this.refreshTokens = refreshTokens;
        this.passwords = passwords;
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.unknownAliasHash = passwords.encode("an-alias-nobody-registered");
    }

    /** Rejects a password that is missing, too short or too long. */
    public static void requireValidPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be " + MIN_PASSWORD_LENGTH + " to " + MAX_PASSWORD_LENGTH + " characters");
        }
    }

    /** Stores the password of a newly registered agent as a hash. */
    public void storePassword(String agentId, String alias, String password) {
        requireValidPassword(password);
        credentials.save(new AgentCredentialEntity(agentId, aliasKey(alias), passwords.encode(password)));
    }

    /** Logs the agent in, taking the same time whether or not the alias exists. */
    public TokenPair login(String alias, String password) {
        if (alias == null || password == null) {
            throw new InvalidCredentialsException(REJECTED_LOGIN);
        }
        var stored = credentials.findByAliasKey(aliasKey(alias));
        String hash = stored.map(AgentCredentialEntity::passwordHash).orElse(unknownAliasHash);
        boolean matches = passwords.matches(password, hash);
        if (stored.isEmpty() || !matches) {
            throw new InvalidCredentialsException(REJECTED_LOGIN);
        }
        return issue(stored.get().agentId());
    }

    /** Uses up the refresh token and issues a new pair; a reused token ends every session of its agent. */
    public synchronized TokenPair refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidCredentialsException(REJECTED_REFRESH);
        }
        RefreshTokenEntity stored = refreshTokens.findById(hash(refreshToken))
                .orElseThrow(() -> new InvalidCredentialsException(REJECTED_REFRESH));
        if (stored.revoked()) {
            revokeAll(stored.agentId());
        }
        if (!stored.usableAt(clock.instant())) {
            throw new InvalidCredentialsException(REJECTED_REFRESH);
        }
        stored.revoke();
        refreshTokens.save(stored);
        return issue(stored.agentId());
    }

    private TokenPair issue(String agentId) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtConfiguration.ISSUER)
                .audience(List.of(JwtConfiguration.AUDIENCE))
                .subject(agentId)
                .issuedAt(now)
                .expiresAt(now.plus(ACCESS_TOKEN_LIFETIME))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        String refreshToken = newRefreshToken();
        refreshTokens.save(new RefreshTokenEntity(hash(refreshToken), agentId, now.plus(REFRESH_TOKEN_LIFETIME)));
        return new TokenPair(agentId, accessToken, refreshToken, ACCESS_TOKEN_LIFETIME.toSeconds());
    }

    private void revokeAll(String agentId) {
        List<RefreshTokenEntity> issued = refreshTokens.findByAgentId(agentId);
        issued.forEach(RefreshTokenEntity::revoke);
        refreshTokens.saveAll(issued);
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String aliasKey(String alias) {
        return alias.toLowerCase(Locale.ROOT);
    }

    private static String hash(String refreshToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is not available", missing);
        }
    }
}
