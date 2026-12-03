package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UserProfileUpdateRequest(
        @Size(max = 100) String fullName,
        Set<String> skills,
        Boolean available,
        @Min(1) @Max(20) Integer maxActiveTasks) {
}
