package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.security.InvalidCredentialsException;
import dev.erizo.firewall.community.AliasTakenException;
import dev.erizo.firewall.community.DailyChallengeNotPublishedException;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRejectedException;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.community.UnknownMatchException;
import dev.erizo.firewall.content.UnknownMapException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns every error into RFC 9457 Problem Details with a type under /problems/ and no internals. */
@RestControllerAdvice
public class ProblemDetailsHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ProblemDetailsHandler.class);
    private static final String UNEXPECTED = "The server could not complete the request";

    /** A missing agent, match, level or a daily challenge not published yet. */
    @ExceptionHandler({UnknownAgentException.class, UnknownMatchException.class, UnknownMapException.class,
            DailyChallengeNotPublishedException.class})
    public ResponseEntity<ProblemDetail> notFound(RuntimeException missing, HttpServletRequest request) {
        return respond(ProblemType.NOT_FOUND, missing.getMessage(), request);
    }

    /** A request that breaks a rule of the game or of the contract. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> invalid(IllegalArgumentException invalid, HttpServletRequest request) {
        return respond(ProblemType.INVALID_REQUEST, invalid.getMessage(), request);
    }

    /** A login or refresh that does not prove who the agent is. */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ProblemDetail> invalidCredentials(
            InvalidCredentialsException rejected, HttpServletRequest request) {
        return respond(ProblemType.UNAUTHORIZED, rejected.getMessage(), request);
    }

    /** A private resource of another agent. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> forbidden(AccessDeniedException denied, HttpServletRequest request) {
        return respond(ProblemType.FORBIDDEN, denied.getMessage(), request);
    }

    /** An alias another agent already uses. */
    @ExceptionHandler(AliasTakenException.class)
    public ResponseEntity<ProblemDetail> aliasTaken(AliasTakenException taken, HttpServletRequest request) {
        return respond(ProblemType.ALIAS_TAKEN, taken.getMessage(), request);
    }

    /** A second daily challenge match for the same day. */
    @ExceptionHandler(DuplicateDailyMatchException.class)
    public ResponseEntity<ProblemDetail> duplicateDailyMatch(
            DuplicateDailyMatchException duplicate, HttpServletRequest request) {
        return respond(ProblemType.DUPLICATE_DAILY_MATCH, duplicate.getMessage(), request);
    }

    /** A match that can no longer be withdrawn. */
    @ExceptionHandler(MatchNotDraftException.class)
    public ResponseEntity<ProblemDetail> notDraft(MatchNotDraftException notDraft, HttpServletRequest request) {
        return respond(ProblemType.MATCH_NOT_DRAFT, notDraft.getMessage(), request);
    }

    /** A match whose replay did not reach its score or that holds an illegal command. */
    @ExceptionHandler(MatchRejectedException.class)
    public ResponseEntity<ProblemDetail> rejected(MatchRejectedException rejected, HttpServletRequest request) {
        return respond(ProblemType.MATCH_REJECTED, rejected.getMessage(), request);
    }

    /** Anything unexpected: logged on the server, reported without details. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> unexpected(Exception failure, HttpServletRequest request) {
        LOG.error("Request {} failed", request.getRequestURI(), failure);
        return respond(ProblemType.INTERNAL_ERROR, UNEXPECTED, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception failure, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        ProblemType type = ProblemType.forFrameworkStatus(status);
        String detail = type == ProblemType.NOT_FOUND ? "Nothing found at " + path : frameworkDetail(body, status);
        return ResponseEntity.status(status).headers(headers).body(type.problem(status, detail, path));
    }

    private static String frameworkDetail(Object body, HttpStatusCode status) {
        return Optional.ofNullable(body)
                .filter(ProblemDetail.class::isInstance)
                .map(ProblemDetail.class::cast)
                .map(ProblemDetail::getDetail)
                .orElse("The request could not be handled (" + status.value() + ")");
    }

    private static ResponseEntity<ProblemDetail> respond(ProblemType type, String detail, HttpServletRequest request) {
        return ResponseEntity.status(type.status()).body(type.problem(detail, request.getRequestURI()));
    }
}
