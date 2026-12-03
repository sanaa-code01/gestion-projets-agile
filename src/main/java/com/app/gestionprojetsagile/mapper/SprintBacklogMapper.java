package com.app.gestionprojetsagile.mapper;

import com.app.gestionprojetsagile.dto.response.SprintResponse;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import org.springframework.stereotype.Component;

@Component
public class SprintBacklogMapper {

    public SprintResponse toResponse(SprintBacklog sprint) {
        return new SprintResponse(
                sprint.getId(),
                sprint.getName(),
                sprint.getGoal(),
                sprint.getStartDate(),
                sprint.getEndDate(),
                sprint.getStatus(),
                sprint.getProductBacklog().getId(),
                sprint.getUserStories().size(),
                sprint.totalPoints(),
                sprint.getCommittedPoints(),
                sprint.getCompletedPoints());
    }
}
