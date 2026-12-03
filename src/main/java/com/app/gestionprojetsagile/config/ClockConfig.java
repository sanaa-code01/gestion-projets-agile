package com.app.gestionprojetsagile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Injecting a Clock (instead of calling LocalDate.now() directly) makes date-based
 * reports such as the burndown chart testable.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
