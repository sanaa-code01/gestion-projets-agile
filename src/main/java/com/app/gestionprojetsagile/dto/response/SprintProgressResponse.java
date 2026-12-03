package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.SprintStatus;

public record SprintProgressResponse(
        Long sprintId,
        String sprintName,
        SprintStatus status,
        int totalStories,
        long todoStories,
        long inProgressStories,
        long doneStories,
        int totalPoints,
        int completedPoints,
        double completionPercent,
        long todoTasks,
        long inProgressTasks,
        long doneTasks,
        long daysRemaining) {
}
