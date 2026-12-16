package dev.erizo.firewall.validator;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Replays the matches the API sends and answers whether their scores hold. */
@RestController
@RequestMapping("/api/v1/validations")
public class ValidationController {

    private final ReplayService replays;

    public ValidationController(ReplayService replays) {
        this.replays = replays;
    }

    /** Replays one match. */
    @PostMapping
    public ValidationResult validate(@RequestBody ValidationRequest request) {
        return replays.validate(request);
    }
}
