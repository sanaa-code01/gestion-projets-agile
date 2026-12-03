package com.app.gestionprojetsagile.dto.request;

import com.app.gestionprojetsagile.enums.Status;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull Status status) {
}
