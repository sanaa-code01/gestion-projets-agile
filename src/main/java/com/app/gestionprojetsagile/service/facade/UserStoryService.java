package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.UserStoryFilter;
import com.app.gestionprojetsagile.dto.request.UserStoryRequest;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * CRUD, search and workflow of User Stories.
 * Prioritisation and acceptance criteria have their own interfaces (Interface Segregation).
 */
public interface UserStoryService {

    UserStoryResponse create(Long productBacklogId, UserStoryRequest request);

    UserStoryResponse update(Long id, UserStoryRequest request);

    void delete(Long id);

    UserStoryResponse findById(Long id);

    Page<UserStoryResponse> search(Long productBacklogId, UserStoryFilter filter, Pageable pageable);

    UserStoryResponse changeStatus(Long id, Status status);

    /** @param epicId null to unlink the story from its epic */
    UserStoryResponse linkToEpic(Long id, Long epicId);
}
