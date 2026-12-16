package dev.erizo.firewall.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.api.web.ProblemType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;

/** Answers a request without a valid access token with 401 Problem Details and a Bearer challenge. */
public class ProblemAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final String DETAIL = "A valid access token is required";

    private final BearerTokenAuthenticationEntryPoint challenge = new BearerTokenAuthenticationEntryPoint();
    private final ObjectMapper json;

    public ProblemAuthenticationEntryPoint(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException failure)
            throws IOException {
        challenge.commence(request, response, failure);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(response.getOutputStream(), ProblemType.UNAUTHORIZED.problem(DETAIL, request.getRequestURI()));
    }
}
