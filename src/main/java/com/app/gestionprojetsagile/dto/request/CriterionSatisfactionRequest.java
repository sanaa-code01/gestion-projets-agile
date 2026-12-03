package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.NotNull;

public record CriterionSatisfactionRequest(@NotNull Boolean satisfied) {
}
