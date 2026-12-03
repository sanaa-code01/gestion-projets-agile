package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.Status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public record UserStoryResponse(
        Long id,
        String title,
        String description,
        Integer priority,
        Double priorityScore,
        MoscowPriority moscow,
        int businessValue,
        int urgency,
        int riskReduction,
        int storyPoints,
        Status status,
        Long epicId,
        String epicTitle,
        Long productBacklogId,
        Long sprintBacklogId,
        String sprintName,
        List<AcceptanceCriterionResponse> acceptanceCriteria,
        Set<Long> dependsOnIds,
        int taskCount,
        long doneTaskCount,
        LocalDateTime completedAt) {
}
