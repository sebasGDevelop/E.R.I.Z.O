package dev.erizo.firewall.api.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

/** Lets an agent reach only its own private resources: the token's subject must be the resource's agent. */
public final class OwnershipGuard {

    private OwnershipGuard() {
    }

    /** Fails with 403 unless the access token belongs to the given agent. */
    public static void requireOwner(Jwt token, String agentId) {
        if (token == null || !token.getSubject().equals(agentId)) {
            throw new AccessDeniedException("This resource belongs to another agent");
        }
    }
}
