package com.app.gestionprojetsagile.mapper;

import com.app.gestionprojetsagile.dto.response.TaskResponse;
import com.app.gestionprojetsagile.entity.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getRequiredSkill(),
                task.getEstimatedHours(),
                task.getUserStory().getId(),
                task.getAssignee() != null ? task.getAssignee().getId() : null,
                task.getAssignee() != null ? task.getAssignee().getUsername() : null,
                task.getCompletedAt());
    }
}
