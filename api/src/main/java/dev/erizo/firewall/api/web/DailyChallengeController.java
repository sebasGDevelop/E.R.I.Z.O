package dev.erizo.firewall.api.web;

import dev.erizo.firewall.api.web.dto.DailyChallengeDto;
import dev.erizo.firewall.application.GetDailyChallengeUseCase;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Serves the challenge of each day. */
@RestController
@RequestMapping("/api/v1/daily-challenges")
public class DailyChallengeController {

    private final GetDailyChallengeUseCase dailyChallenges;

    public DailyChallengeController(GetDailyChallengeUseCase dailyChallenges) {
        this.dailyChallenges = dailyChallenges;
    }

    /** The challenge of the given day. */
    @GetMapping("/{date}")
    public DailyChallengeDto challenge(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return DailyChallengeDto.from(dailyChallenges.challengeFor(date));
    }
}
