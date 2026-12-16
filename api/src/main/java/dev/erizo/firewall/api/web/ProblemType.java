package dev.erizo.firewall.api.web;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/** The kinds of problem the API reports, each with its type URI, title and usual status. */
public enum ProblemType {
    INVALID_REQUEST("invalid-request", "Invalid request", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED("unauthorized", "Unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("forbidden", "Forbidden", HttpStatus.FORBIDDEN),
    NOT_FOUND("not-found", "Not found", HttpStatus.NOT_FOUND),
    ALIAS_TAKEN("alias-taken", "Alias taken", HttpStatus.CONFLICT),
    DUPLICATE_DAILY_MATCH("duplicate-daily-match", "Daily match already submitted", HttpStatus.CONFLICT),
    MATCH_NOT_DRAFT("match-not-draft", "Match is not a draft", HttpStatus.CONFLICT),
    MATCH_REJECTED("match-rejected", "Match rejected", HttpStatus.UNPROCESSABLE_ENTITY),
    TOO_MANY_REQUESTS("too-many-requests", "Too many requests", HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL_ERROR("internal-error", "Internal error", HttpStatus.INTERNAL_SERVER_ERROR);

    private static final String BASE = "/problems/";

    private final URI type;
    private final String title;
    private final HttpStatus status;

    ProblemType(String slug, String title, HttpStatus status) {
        this.type = URI.create(BASE + slug);
        this.title = title;
        this.status = status;
    }

    /** The problem kind that fits an error status raised by the web framework itself. */
    public static ProblemType forFrameworkStatus(HttpStatusCode status) {
        if (status.value() == HttpStatus.NOT_FOUND.value()) {
            return NOT_FOUND;
        }
        return status.is4xxClientError() ? INVALID_REQUEST : INTERNAL_ERROR;
    }

    /** A problem of this kind with its usual status. */
    public ProblemDetail problem(String detail, String path) {
        return problem(status, detail, path);
    }

    /** A problem of this kind with the given status. */
    public ProblemDetail problem(HttpStatusCode statusCode, String detail, String path) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(statusCode, detail);
        problem.setType(type);
        problem.setTitle(title);
        problem.setInstance(URI.create(path));
        return problem;
    }

    public HttpStatus status() {
        return status;
    }
}
