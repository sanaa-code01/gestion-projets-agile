package com.app.gestionprojetsagile.dto.request;

import com.app.gestionprojetsagile.enums.MoscowPriority;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

/**
 * Creation / update of a User Story. Prioritisation factors are optional (default 1).
 */
public record UserStoryRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        Long epicId,
        MoscowPriority moscow,
        @Min(1) @Max(10) Integer businessValue,
        @Min(1) @Max(10) Integer urgency,
        @Min(1) @Max(10) Integer riskReduction,
        @Min(1) @Max(100) Integer storyPoints,
        List<@NotBlank @Size(max = 500) String> acceptanceCriteria,
        Set<Long> dependsOnIds) {
}
