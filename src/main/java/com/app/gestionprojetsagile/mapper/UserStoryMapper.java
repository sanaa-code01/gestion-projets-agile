package com.app.gestionprojetsagile.mapper;

import com.app.gestionprojetsagile.dto.response.AcceptanceCriterionResponse;
import com.app.gestionprojetsagile.dto.response.StorySummary;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.entity.AcceptanceCriterion;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class UserStoryMapper {

    public UserStoryResponse toResponse(UserStory us) {
        List<AcceptanceCriterion> criteria = us.getAcceptanceCriteria();
        List<AcceptanceCriterionResponse> criteriaResponses = IntStream.range(0, criteria.size())
                .mapToObj(i -> new AcceptanceCriterionResponse(
                        i, criteria.get(i).getDescription(), criteria.get(i).isSatisfied()))
                .toList();

        return new UserStoryResponse(
                us.getId(),
                us.getTitle(),
                us.getDescription(),
                us.getPriority(),
                us.getPriorityScore(),
                us.getMoscow(),
                us.getBusinessValue(),
                us.getUrgency(),
                us.getRiskReduction(),
                us.getStoryPoints(),
                us.getStatus(),
                us.getEpic() != null ? us.getEpic().getId() : null,
                us.getEpic() != null ? us.getEpic().getTitle() : null,
                us.getProductBacklog().getId(),
                us.getSprintBacklog() != null ? us.getSprintBacklog().getId() : null,
                us.getSprintBacklog() != null ? us.getSprintBacklog().getName() : null,
                criteriaResponses,
                us.getDependsOn().stream().map(UserStory::getId).collect(Collectors.toSet()),
                us.getTasks().size(),
                us.getTasks().stream().filter(t -> t.getStatus() == Status.DONE).count(),
                us.getCompletedAt());
    }

    public StorySummary toSummary(UserStory us) {
        return new StorySummary(us.getId(), us.getTitle(), us.getStoryPoints(), us.getStatus());
    }
}
