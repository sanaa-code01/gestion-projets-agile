package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.SprintRequest;
import com.app.gestionprojetsagile.dto.response.SprintBoardResponse;
import com.app.gestionprojetsagile.dto.response.SprintResponse;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.mapper.SprintBacklogMapper;
import com.app.gestionprojetsagile.mapper.TaskMapper;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.SprintBacklogRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.service.facade.SprintBacklogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintBacklogMapper sprintMapper;
    private final UserStoryMapper userStoryMapper;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    public SprintResponse create(Long productBacklogId, SprintRequest request) {
        ProductBacklog backlog = productBacklogRepository.getOrThrow(productBacklogId);
        SprintBacklog sprint = new SprintBacklog(request.name(), request.goal(),
                request.startDate(), request.endDate(), backlog);
        return sprintMapper.toResponse(sprintRepository.save(sprint));
    }

    @Override
    @Transactional
    public SprintResponse update(Long id, SprintRequest request) {
        SprintBacklog sprint = sprintRepository.getOrThrow(id);
        if (!sprint.getStatus().isEditable()) {
            throw new BusinessRuleException("Un sprint clôturé ne peut plus être modifié");
        }
        sprint.setName(request.name());
        sprint.setGoal(request.goal());
        sprint.setStartDate(request.startDate());
        sprint.setEndDate(request.endDate());
        return sprintMapper.toResponse(sprint);
    }

    /** Only a sprint that has not started can be deleted; its stories go back to the Product Backlog. */
    @Override
    @Transactional
    public void delete(Long id) {
        SprintBacklog sprint = sprintRepository.getOrThrow(id);
        if (sprint.getStatus() != SprintStatus.PLANNED) {
            throw new BusinessRuleException("Seul un sprint planifié (non démarré) peut être supprimé");
        }
        sprint.getUserStories().forEach(UserStory::returnToProductBacklog);
        sprint.getUserStories().clear();
        sprint.getProductBacklog().getSprints().remove(sprint);
        sprintRepository.delete(sprint);
    }

    @Override
    public SprintResponse findById(Long id) {
        return sprintMapper.toResponse(sprintRepository.getOrThrow(id));
    }

    @Override
    public List<SprintResponse> findByProductBacklog(Long productBacklogId) {
        productBacklogRepository.getOrThrow(productBacklogId);
        return sprintRepository.findByProductBacklogIdOrderByStartDateAsc(productBacklogId).stream()
                .map(sprintMapper::toResponse).toList();
    }

    /** Sprint planning: selects User Stories from the Product Backlog. */
    @Override
    @Transactional
    public SprintResponse addUserStories(Long sprintId, List<Long> userStoryIds) {
        SprintBacklog sprint = sprintRepository.getOrThrow(sprintId);
        for (Long storyId : userStoryIds) {
            UserStory story = userStoryRepository.getOrThrow(storyId);
            SprintBacklog previous = story.getSprintBacklog();
            story.moveToSprint(sprint); // validates the business rules
            if (previous != null && previous != sprint) {
                previous.getUserStories().remove(story);
            }
            if (!sprint.getUserStories().contains(story)) {
                sprint.getUserStories().add(story);
            }
        }
        return sprintMapper.toResponse(sprint);
    }

    @Override
    @Transactional
    public SprintResponse removeUserStory(Long sprintId, Long userStoryId) {
        SprintBacklog sprint = sprintRepository.getOrThrow(sprintId);
        UserStory story = userStoryRepository.getOrThrow(userStoryId);
        if (!sprint.getStatus().isEditable()) {
            throw new BusinessRuleException("Impossible de modifier un sprint clôturé");
        }
        if (story.getSprintBacklog() == null || !story.getSprintBacklog().getId().equals(sprintId)) {
            throw new BusinessRuleException("Cette User Story n'appartient pas à ce sprint");
        }
        story.returnToProductBacklog();
        sprint.getUserStories().remove(story);
        return sprintMapper.toResponse(sprint);
    }

    @Override
    @Transactional
    public SprintResponse start(Long id) {
        SprintBacklog sprint = sprintRepository.getOrThrow(id);
        if (sprintRepository.existsByProductBacklogIdAndStatus(
                sprint.getProductBacklog().getId(), SprintStatus.ACTIVE)) {
            throw new BusinessRuleException("Un autre sprint est déjà en cours pour ce Product Backlog");
        }
        if (sprint.getUserStories().isEmpty()) {
            throw new BusinessRuleException("Impossible de démarrer un sprint sans User Story");
        }
        sprint.start();
        return sprintMapper.toResponse(sprint);
    }

    @Override
    @Transactional
    public SprintResponse close(Long id) {
        SprintBacklog sprint = sprintRepository.getOrThrow(id);
        sprint.close();
        return sprintMapper.toResponse(sprint);
    }

    @Override
    public SprintBoardResponse getBoard(Long id) {
        SprintBacklog sprint = sprintRepository.getOrThrow(id);
        List<SprintBoardResponse.StoryWithTasks> stories = new ArrayList<>();
        sprint.getUserStories().stream()
                .sorted(Comparator.comparing(UserStory::getPriority))
                .forEach(us -> stories.add(new SprintBoardResponse.StoryWithTasks(
                        userStoryMapper.toResponse(us),
                        us.getTasks().stream().map(taskMapper::toResponse).toList())));
        return new SprintBoardResponse(sprintMapper.toResponse(sprint), stories);
    }
}
