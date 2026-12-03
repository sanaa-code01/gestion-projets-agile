package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SprintRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String goal,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate) {

    @AssertTrue(message = "La date de fin doit être après la date de début")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || endDate.isAfter(startDate);
    }
}
