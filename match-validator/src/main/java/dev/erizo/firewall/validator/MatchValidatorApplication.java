package dev.erizo.firewall.validator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the service that replays submitted matches to confirm their scores. */
@SpringBootApplication
public class MatchValidatorApplication {

    /** Runs the match validator. */
    public static void main(String[] args) {
        SpringApplication.run(MatchValidatorApplication.class, args);
    }
}
