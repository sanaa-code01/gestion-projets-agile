package com.app.gestionprojetsagile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Acceptance criterion of a User Story (value object).
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AcceptanceCriterion {

    @Column(name = "criterion", nullable = false, length = 500)
    private String description;

    @Column(name = "satisfied", nullable = false)
    private boolean satisfied;
}
