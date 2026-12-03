package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.UserStoryFilter;
import com.app.gestionprojetsagile.dto.request.UserStoryRequest;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.entity.AcceptanceCriterion;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.EpicRepository;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.repository.UserStorySpecifications;
import com.app.gestionprojetsagile.service.facade.UserStoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserStoryServiceImpl implements UserStoryService {

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final EpicRepository epicRepository;
    private final UserStoryMapper mapper;

    @Override
    @Transactional
    public UserStoryResponse create(Long productBacklogId, UserStoryRequest request) {
        ProductBacklog backlog = productBacklogRepository.getOrThrow(productBacklogId);
        UserStory story = new UserStory();
        story.setProductBacklog(backlog);
        // New stories go to the bottom of the backlog until it is (re)prioritised
        story.setPriority((int) userStoryRepository.countByProductBacklogId(productBacklogId) + 1);
        apply(story, request);
        return mapper.toResponse(userStoryRepository.save(story));
    }

    @Override
    @Transactional
    public UserStoryResponse update(Long id, UserStoryRequest request) {
        UserStory story = userStoryRepository.getOrThrow(id);
        apply(story, request);
        return mapper.toResponse(story);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        UserStory story = userStoryRepository.getOrThrow(id);
        // remove the links "X depends on story" before deleting it
        userStoryRepository.findByProductBacklogId(story.getProductBacklog().getId())
                .forEach(other -> other.getDependsOn().remove(story));
        if (story.getSprintBacklog() != null) {
            story.getSprintBacklog().getUserStories().remove(story);
        }
        story.getProductBacklog().getUserStories().remove(story);
        userStoryRepository.delete(story);
    }

    @Override
    public UserStoryResponse findById(Long id) {
        return mapper.toResponse(userStoryRepository.getOrThrow(id));
    }

    @Override
    public Page<UserStoryResponse> search(Long productBacklogId, UserStoryFilter filter, Pageable pageable) {
        productBacklogRepository.getOrThrow(productBacklogId);
        UserStoryFilter f = filter != null ? filter : UserStoryFilter.none();
        return userStoryRepository.findAll(UserStorySpecifications.matching(productBacklogId, f), pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional
    public UserStoryResponse changeStatus(Long id, Status status) {
        UserStory story = userStoryRepository.getOrThrow(id);
        story.changeStatus(status);
        return mapper.toResponse(story);
    }

    @Override
    @Transactional
    public UserStoryResponse linkToEpic(Long id, Long epicId) {
        UserStory story = userStoryRepository.getOrThrow(id);
        story.linkToEpic(epicId == null ? null : epicRepository.getOrThrow(epicId));
        return mapper.toResponse(story);
    }

    // ------------------------------------------------------------------ helpers

    private void apply(UserStory story, UserStoryRequest request) {
        story.setTitle(request.title());
        story.setDescription(request.description());
        if (request.moscow() != null) {
            story.setMoscow(request.moscow());
        }
        if (request.businessValue() != null) {
            story.setBusinessValue(request.businessValue());
        }
        if (request.urgency() != null) {
            story.setUrgency(request.urgency());
        }
        if (request.riskReduction() != null) {
            story.setRiskReduction(request.riskReduction());
        }
        if (request.storyPoints() != null) {
            story.setStoryPoints(request.storyPoints());
        }
        story.linkToEpic(request.epicId() == null ? null : epicRepository.getOrThrow(request.epicId()));

        if (request.acceptanceCriteria() != null) {
            replaceAcceptanceCriteria(story, request.acceptanceCriteria());
        }
        if (request.dependsOnIds() != null) {
            story.getDependsOn().clear();
            for (Long dependencyId : request.dependsOnIds()) {
                UserStory dependency = userStoryRepository.getOrThrow(dependencyId);
                if (!dependency.getProductBacklog().getId().equals(story.getProductBacklog().getId())) {
                    throw new BusinessRuleException("Une dépendance doit appartenir au même Product Backlog");
                }
                story.addDependency(dependency);
            }
        }
    }

    /** Keeps the "satisfied" flag of criteria whose text did not change. */
    private void replaceAcceptanceCriteria(UserStory story, List<String> descriptions) {
        Map<String, Boolean> previous = new HashMap<>();
        story.getAcceptanceCriteria().forEach(c -> previous.put(c.getDescription(), c.isSatisfied()));
        story.getAcceptanceCriteria().clear();
        descriptions.forEach(d -> story.getAcceptanceCriteria()
                .add(new AcceptanceCriterion(d, previous.getOrDefault(d, false))));
    }
}
