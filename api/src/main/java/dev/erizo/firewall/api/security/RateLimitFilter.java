package dev.erizo.firewall.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.api.web.ProblemType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/** Limits each agent to 2 heartbeats a minute and 10 match submissions an hour, answering 429 beyond that. */
public class RateLimitFilter extends OncePerRequestFilter {

    private static final List<Limit> LIMITS = List.of(
            new Limit("heartbeats", "/api/v1/agents/*/heartbeats", 2, Duration.ofMinutes(1)),
            new Limit("matches", "/api/v1/matches", 10, Duration.ofHours(1)));
    private static final AntPathMatcher PATHS = new AntPathMatcher();
    private static final AuthenticationTrustResolver ANONYMOUS = new AuthenticationTrustResolverImpl();

    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
    private final Clock clock;
    private final ObjectMapper json;

    public RateLimitFilter(Clock clock, ObjectMapper json) {
        this.clock = clock;
        this.json = json;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Optional<Limit> limit = limitFor(request);
        Optional<String> agentId = agentId();
        if (limit.isEmpty() || agentId.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }
        Instant now = clock.instant();
        TokenBucket bucket = buckets.computeIfAbsent(limit.get().name() + ":" + agentId.get(),
                key -> new TokenBucket(limit.get().requests(), limit.get().window(), now));
        if (bucket.tryTake(now)) {
            chain.doFilter(request, response);
            return;
        }
        refuse(request, response, limit.get(), bucket.untilNextToken(now));
    }

    private static Optional<Limit> limitFor(HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) {
            return Optional.empty();
        }
        return LIMITS.stream().filter(limit -> PATHS.match(limit.path(), request.getRequestURI())).findFirst();
    }

    private static Optional<String> agentId() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(authentication -> !ANONYMOUS.isAnonymous(authentication))
                .map(Authentication::getName);
    }

    private void refuse(HttpServletRequest request, HttpServletResponse response, Limit limit, Duration retryAfter)
            throws IOException {
        response.setStatus(ProblemType.TOO_MANY_REQUESTS.status().value());
        response.setHeader("Retry-After", String.valueOf(retryAfter.toSeconds()));
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        String detail = "At most " + limit.requests() + " " + limit.name() + " per " + limit.describedWindow();
        json.writeValue(response.getOutputStream(),
                ProblemType.TOO_MANY_REQUESTS.problem(detail, request.getRequestURI()));
    }

    private record Limit(String name, String path, int requests, Duration window) {

        String describedWindow() {
            return window.toHours() >= 1 ? "hour" : "minute";
        }
    }
}
