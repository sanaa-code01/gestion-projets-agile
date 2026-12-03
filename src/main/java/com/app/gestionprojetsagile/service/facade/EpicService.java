package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.EpicRequest;
import com.app.gestionprojetsagile.dto.response.EpicResponse;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;

import java.util.List;

public interface EpicService {

    EpicResponse create(Long productBacklogId, EpicRequest request);

    EpicResponse update(Long id, EpicRequest request);

    void delete(Long id);

    EpicResponse findById(Long id);

    List<EpicResponse> findByProductBacklog(Long productBacklogId);

    /** "Visualisation des User Stories liées à chaque Epic" */
    List<UserStoryResponse> findUserStories(Long epicId);
}
