package dev.erizo.firewall.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

/**
 * Stateless HTTPS-only security for the API: HSTS and the browser security headers on every answer, public
 * content and leaderboards, a JWT access token for everything that belongs to an agent and per-agent rate limits.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String CONTENT_SECURITY_POLICY = "default-src 'none'; frame-ancestors 'none'";
    private static final long HSTS_MAX_AGE_SECONDS = Duration.ofDays(365).toSeconds();

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, ObjectMapper json, ObjectProvider<Clock> clock)
            throws Exception {
        ProblemAuthenticationEntryPoint unauthorized = new ProblemAuthenticationEntryPoint(json);
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(HSTS_MAX_AGE_SECONDS))
                        .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
                        .frameOptions(frame -> frame.deny())
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER)))
                .authorizeHttpRequests(SecurityConfig::access)
                .oauth2ResourceServer(server -> server
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(unauthorized))
                .exceptionHandling(failures -> failures.authenticationEntryPoint(unauthorized))
                .addFilterAfter(new RateLimitFilter(clock.getIfAvailable(Clock::systemUTC), json),
                        BearerTokenAuthenticationFilter.class);
        return http.build();
    }

    private static void access(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests) {
        requests.requestMatchers(HttpMethod.POST, "/api/v1/sessions", "/api/v1/sessions/refresh", "/api/v1/agents")
                .permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/agents/*/profile", "/api/v1/agents/*/achievements")
                .authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/agents/*", "/api/v1/maps/**", "/api/v1/towers",
                        "/api/v1/daily-challenges/**", "/api/v1/leaderboards/**", "/api/v1/achievements")
                .permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated();
    }
}
