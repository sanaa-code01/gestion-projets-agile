package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.EpicRequest;
import com.app.gestionprojetsagile.dto.response.EpicResponse;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.entity.Epic;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.mapper.EpicMapper;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.EpicRepository;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.service.facade.EpicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EpicServiceImpl implements EpicService {

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryRepository userStoryRepository;
    private final EpicMapper epicMapper;
    private final UserStoryMapper userStoryMapper;

    @Override
    @Transactional
    public EpicResponse create(Long productBacklogId, EpicRequest request) {
        var backlog = productBacklogRepository.getOrThrow(productBacklogId);
        Epic epic = new Epic(request.title(), request.description(), backlog);
        return epicMapper.toResponse(epicRepository.save(epic));
    }

    @Override
    @Transactional
    public EpicResponse update(Long id, EpicRequest request) {
        Epic epic = epicRepository.getOrThrow(id);
        epic.setTitle(request.title());
        epic.setDescription(request.description());
        return epicMapper.toResponse(epic);
    }

    /** The stories of the epic are kept: they are only unlinked. */
    @Override
    @Transactional
    public void delete(Long id) {
        Epic epic = epicRepository.getOrThrow(id);
        epic.getUserStories().forEach(us -> us.linkToEpic(null));
        epic.getUserStories().clear();
        epic.getProductBacklog().getEpics().remove(epic);
        epicRepository.delete(epic);
    }

    @Override
    public EpicResponse findById(Long id) {
        return epicMapper.toResponse(epicRepository.getOrThrow(id));
    }

    @Override
    public List<EpicResponse> findByProductBacklog(Long productBacklogId) {
        productBacklogRepository.getOrThrow(productBacklogId);
        return epicRepository.findByProductBacklogId(productBacklogId).stream()
                .map(epicMapper::toResponse).toList();
    }

    @Override
    public List<UserStoryResponse> findUserStories(Long epicId) {
        epicRepository.getOrThrow(epicId);
        return userStoryRepository.findByEpicId(epicId).stream()
                .sorted(Comparator.comparing(UserStory::getPriority))
                .map(userStoryMapper::toResponse).toList();
    }
}
