package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.TaskRequest;
import com.app.gestionprojetsagile.dto.response.TaskResponse;
import com.app.gestionprojetsagile.enums.Status;

import java.util.List;

public interface TaskService {

    TaskResponse create(Long userStoryId, TaskRequest request);

    TaskResponse update(Long id, TaskRequest request);

    void delete(Long id);

    TaskResponse findById(Long id);

    List<TaskResponse> findByUserStory(Long userStoryId);

    List<TaskResponse> findMyTasks();

    TaskResponse changeStatus(Long id, Status status);

    TaskResponse assign(Long id, Long developerId);

    /** Picks the best developer automatically (skills + availability + load). */
    TaskResponse autoAssign(Long id);

    TaskResponse unassign(Long id);
}
