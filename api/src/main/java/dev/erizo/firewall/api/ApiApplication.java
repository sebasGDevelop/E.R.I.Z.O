package dev.erizo.firewall.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the Tubérculos vs Plagas content and community API. */
@SpringBootApplication
public class ApiApplication {

    /** Runs the API server. */
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
