package com.app.gestionprojetsagile.service.prioritization;

import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * <b>Factory / Registry</b>: Spring injects every {@link PrioritizationStrategy} bean;
 * the factory returns the one matching the requested technique.
 * Dependency Inversion: callers depend on the interface, never on a concrete strategy.
 */
@Component
public class PrioritizationStrategyFactory {

    private final Map<PrioritizationTechnique, PrioritizationStrategy> strategies =
            new EnumMap<>(PrioritizationTechnique.class);

    public PrioritizationStrategyFactory(List<PrioritizationStrategy> available) {
        available.forEach(s -> strategies.put(s.technique(), s));
    }

    public PrioritizationStrategy get(PrioritizationTechnique technique) {
        PrioritizationStrategy strategy = strategies.get(technique);
        if (strategy == null) {
            throw new IllegalArgumentException("Technique de priorisation non supportée : " + technique);
        }
        return strategy;
    }
}
