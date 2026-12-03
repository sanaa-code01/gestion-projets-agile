package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.entity.AcceptanceCriterion;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.service.facade.AcceptanceCriteriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AcceptanceCriteriaServiceImpl implements AcceptanceCriteriaService {

    private final UserStoryRepository userStoryRepository;
    private final UserStoryMapper mapper;

    @Override
    public UserStoryResponse add(Long userStoryId, String description) {
        UserStory story = userStoryRepository.getOrThrow(userStoryId);
        story.getAcceptanceCriteria().add(new AcceptanceCriterion(description, false));
        return mapper.toResponse(story);
    }

    @Override
    public UserStoryResponse setSatisfied(Long userStoryId, int index, boolean satisfied) {
        UserStory story = userStoryRepository.getOrThrow(userStoryId);
        criterion(story, index).setSatisfied(satisfied);
        return mapper.toResponse(story);
    }

    @Override
    public UserStoryResponse remove(Long userStoryId, int index) {
        UserStory story = userStoryRepository.getOrThrow(userStoryId);
        criterion(story, index);
        story.getAcceptanceCriteria().remove(index);
        return mapper.toResponse(story);
    }

    private AcceptanceCriterion criterion(UserStory story, int index) {
        if (index < 0 || index >= story.getAcceptanceCriteria().size()) {
            throw new ResourceNotFoundException("Critère d'acceptation n°" + index + " introuvable");
        }
        return story.getAcceptanceCriteria().get(index);
    }
}
