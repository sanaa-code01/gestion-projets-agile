package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.Status;

import java.time.LocalDateTime;

public record TaskResponse(Long id, String title, String description, Status status, String requiredSkill,
                           Integer estimatedHours, Long userStoryId, Long assigneeId, String assigneeUsername,
                           LocalDateTime completedAt) {
}
