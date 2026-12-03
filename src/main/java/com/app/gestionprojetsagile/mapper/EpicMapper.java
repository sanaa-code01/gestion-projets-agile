package com.app.gestionprojetsagile.mapper;

import com.app.gestionprojetsagile.dto.response.EpicResponse;
import com.app.gestionprojetsagile.entity.Epic;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import org.springframework.stereotype.Component;

@Component
public class EpicMapper {

    public EpicResponse toResponse(Epic epic) {
        var stories = epic.getUserStories();
        return new EpicResponse(
                epic.getId(),
                epic.getTitle(),
                epic.getDescription(),
                epic.getProductBacklog().getId(),
                stories.size(),
                stories.stream().filter(us -> us.getStatus() == Status.DONE).count(),
                stories.stream().mapToInt(UserStory::getStoryPoints).sum());
    }
}
