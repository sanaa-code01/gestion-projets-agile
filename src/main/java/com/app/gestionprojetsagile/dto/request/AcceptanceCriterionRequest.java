package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AcceptanceCriterionRequest(@NotBlank @Size(max = 500) String description) {
}
