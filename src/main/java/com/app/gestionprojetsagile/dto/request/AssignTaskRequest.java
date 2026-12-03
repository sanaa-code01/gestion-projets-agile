package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.NotNull;

public record AssignTaskRequest(@NotNull Long developerId) {
}
