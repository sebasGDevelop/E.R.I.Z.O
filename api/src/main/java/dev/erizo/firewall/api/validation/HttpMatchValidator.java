package dev.erizo.firewall.api.validation;

import dev.erizo.firewall.application.MatchValidator;
import dev.erizo.firewall.application.MatchVerdict;
import dev.erizo.firewall.community.MatchRecord;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Asks the match validator service to replay a match, through a client that presents the API's certificate. */
public class HttpMatchValidator implements MatchValidator {

    private static final Logger LOG = LoggerFactory.getLogger(HttpMatchValidator.class);

    private final RestClient validator;

    public HttpMatchValidator(RestClient validator) {
        this.validator = validator;
    }

    @Override
    public Optional<MatchVerdict> validate(MatchRecord match, String waveSetVersion, double scoreMultiplier) {
        try {
            ValidationResultDto result = validator.post()
                    .uri("/api/v1/validations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ValidationRequestDto.of(match, waveSetVersion, scoreMultiplier))
                    .retrieve()
                    .body(ValidationResultDto.class);
            return Optional.ofNullable(result)
                    .map(answer -> new MatchVerdict(answer.valid(), answer.serverScore(), answer.reason()));
        } catch (RestClientException unreachable) {
            LOG.warn("Match {} stays pending: the match validator could not be reached ({})", match.id(),
                    unreachable.getMessage());
            return Optional.empty();
        }
    }
}
