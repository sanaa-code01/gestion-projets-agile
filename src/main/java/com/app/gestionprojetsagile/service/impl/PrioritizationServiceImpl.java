package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.response.PrioritizationResult;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.service.facade.PrioritizationService;
import com.app.gestionprojetsagile.service.prioritization.PrioritizationStrategy;
import com.app.gestionprojetsagile.service.prioritization.PrioritizationStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Applies a prioritisation technique to the Product Backlog.
 * This class does not know any formula: it delegates to the selected strategy (Strategy pattern).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PrioritizationServiceImpl implements PrioritizationService {

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final PrioritizationStrategyFactory strategyFactory;
    private final UserStoryMapper mapper;

    @Override
    public PrioritizationResult prioritize(Long productBacklogId, PrioritizationTechnique technique) {
        productBacklogRepository.getOrThrow(productBacklogId);
        PrioritizationStrategy strategy = strategyFactory.get(technique);
        Map<Long, Long> dependents = dependentsCount(productBacklogId);
        List<UserStory> stories = userStoryRepository.findByProductBacklogId(productBacklogId);

        // 1. score the open stories
        Map<Long, Double> scores = new HashMap<>();
        stories.stream()
                .filter(us -> us.getStatus() != Status.DONE)
                .forEach(us -> scores.put(us.getId(),
                        strategy.score(us, dependents.getOrDefault(us.getId(), 0L))));

        // 2. order: highest score first, then the story that unblocks the most others
        Comparator<UserStory> byScore = Comparator
                .comparing((UserStory us) -> scores.get(us.getId()), Comparator.reverseOrder())
                .thenComparing(us -> dependents.getOrDefault(us.getId(), 0L), Comparator.reverseOrder())
                .thenComparing(UserStory::getId);

        List<UserStory> ordered = new ArrayList<>(stories.stream()
                .filter(us -> us.getStatus() != Status.DONE).sorted(byScore).toList());
        // finished stories stay at the bottom
        ordered.addAll(stories.stream().filter(us -> us.getStatus() == Status.DONE)
                .sorted(Comparator.comparing(UserStory::getPriority)).toList());

        // 3. persist the new ranks
        for (int i = 0; i < ordered.size(); i++) {
            UserStory us = ordered.get(i);
            us.setPriority(i + 1);
            if (scores.containsKey(us.getId())) {
                us.setPriorityScore(Math.round(scores.get(us.getId()) * 100.0) / 100.0);
            }
        }
        return new PrioritizationResult(productBacklogId, technique,
                ordered.stream().map(mapper::toResponse).toList());
    }

    @Override
    public UserStoryResponse moveToRank(Long userStoryId, int newRank) {
        UserStory story = userStoryRepository.getOrThrow(userStoryId);
        List<UserStory> ordered = new ArrayList<>(userStoryRepository
                .findByProductBacklogId(story.getProductBacklog().getId()).stream()
                .sorted(Comparator.comparing(UserStory::getPriority).thenComparing(UserStory::getId))
                .toList());
        ordered.remove(story);
        int index = Math.max(0, Math.min(newRank - 1, ordered.size()));
        ordered.add(index, story);
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setPriority(i + 1);
        }
        return mapper.toResponse(story);
    }

    private Map<Long, Long> dependentsCount(Long productBacklogId) {
        Map<Long, Long> result = new HashMap<>();
        for (Object[] row : userStoryRepository.countDependentsByBacklog(productBacklogId)) {
            result.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return result;
    }
}
