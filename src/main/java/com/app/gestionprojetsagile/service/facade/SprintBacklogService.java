package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.SprintRequest;
import com.app.gestionprojetsagile.dto.response.SprintBoardResponse;
import com.app.gestionprojetsagile.dto.response.SprintResponse;

import java.util.List;

public interface SprintBacklogService {

    SprintResponse create(Long productBacklogId, SprintRequest request);

    SprintResponse update(Long id, SprintRequest request);

    void delete(Long id);

    SprintResponse findById(Long id);

    List<SprintResponse> findByProductBacklog(Long productBacklogId);

    SprintResponse addUserStories(Long sprintId, List<Long> userStoryIds);

    SprintResponse removeUserStory(Long sprintId, Long userStoryId);

    SprintResponse start(Long id);

    SprintResponse close(Long id);

    SprintBoardResponse getBoard(Long id);
}
