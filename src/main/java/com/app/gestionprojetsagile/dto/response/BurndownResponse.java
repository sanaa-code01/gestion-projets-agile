package com.app.gestionprojetsagile.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * Burndown chart data. actualRemaining is null for days in the future.
 */
public record BurndownResponse(Long sprintId, String sprintName, int totalPoints, List<Point> points) {

    public record Point(LocalDate date, double idealRemaining, Integer actualRemaining) {
    }
}
