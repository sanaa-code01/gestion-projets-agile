package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductBacklogRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 2000) String description) {
}
