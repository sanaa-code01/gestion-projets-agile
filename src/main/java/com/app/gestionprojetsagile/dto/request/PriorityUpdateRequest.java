package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Manual re-ordering: new rank of the story in the Product Backlog (1 = top). */
public record PriorityUpdateRequest(@NotNull @Min(1) Integer priority) {
}
