package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.SprintStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * History of the sprints of a backlog: stories completed, in progress and upcoming.
 */
public record SprintHistoryResponse(Long productBacklogId, double averageVelocity,
                                    List<SprintEntry> sprints, List<StorySummary> upcomingStories) {

    public record SprintEntry(Long sprintId, String name, SprintStatus status, LocalDate startDate,
                              LocalDate endDate, Integer committedPoints, Integer completedPoints,
                              List<StorySummary> completed, List<StorySummary> inProgress,
                              List<StorySummary> toDo) {
    }
}
