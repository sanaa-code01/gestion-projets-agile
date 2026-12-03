package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.SprintStatus;

import java.time.LocalDate;

public record SprintResponse(Long id, String name, String goal, LocalDate startDate, LocalDate endDate,
                             SprintStatus status, Long productBacklogId, int userStoryCount,
                             int totalPoints, Integer committedPoints, Integer completedPoints) {
}
