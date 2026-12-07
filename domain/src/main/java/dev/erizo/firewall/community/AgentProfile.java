package dev.erizo.firewall.community;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

/** A hedgehog agent: a public alias shown on leaderboards, an optional group and when it joined. */
public record AgentProfile(String id, String alias, String group, Instant createdAt) {

    private static final Pattern ALIAS = Pattern.compile("[A-Za-z0-9][A-Za-z0-9 _-]{1,18}[A-Za-z0-9]");
    private static final Pattern GROUP = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");
    private static final int MAX_GROUP_LENGTH = 20;

    public AgentProfile {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Agent id is required");
        }
        if (alias == null || !ALIAS.matcher(alias).matches()) {
            throw new IllegalArgumentException("Alias must be 3 to 20 letters, digits, spaces, dashes or "
                    + "underscores, starting and ending with a letter or digit");
        }
        group = group == null || group.isBlank() ? null : group;
        if (group != null && (group.length() > MAX_GROUP_LENGTH || !GROUP.matcher(group).matches())) {
            throw new IllegalArgumentException("Group must be up to 20 lowercase letters or digits joined by dashes");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Agent " + alias + ": creation time is required");
        }
    }

    /** The alias in the form used to keep aliases unique regardless of case. */
    public String aliasKey() {
        return alias.toLowerCase(Locale.ROOT);
    }
}
