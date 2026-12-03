package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.request.AssignTaskRequest;
import com.app.gestionprojetsagile.dto.request.StatusUpdateRequest;
import com.app.gestionprojetsagile.dto.request.TaskRequest;
import com.app.gestionprojetsagile.dto.response.TaskResponse;
import com.app.gestionprojetsagile.service.facade.TaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tasks")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/user-stories/{userStoryId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Permissions.TASK_MANAGER)
    public TaskResponse create(@PathVariable Long userStoryId, @Valid @RequestBody TaskRequest request) {
        return taskService.create(userStoryId, request);
    }

    @GetMapping("/user-stories/{userStoryId}/tasks")
    public List<TaskResponse> findByUserStory(@PathVariable Long userStoryId) {
        return taskService.findByUserStory(userStoryId);
    }

    @GetMapping("/tasks/me")
    public List<TaskResponse> myTasks() {
        return taskService.findMyTasks();
    }

    @GetMapping("/tasks/{id}")
    public TaskResponse findById(@PathVariable Long id) {
        return taskService.findById(id);
    }

    @PutMapping("/tasks/{id}")
    @PreAuthorize(Permissions.TASK_MANAGER)
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, request);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Permissions.TASK_MANAGER)
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }

    @PatchMapping("/tasks/{id}/status")
    @PreAuthorize(Permissions.TASK_MANAGER)
    public TaskResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return taskService.changeStatus(id, request.status());
    }

    @PutMapping("/tasks/{id}/assignee")
    @PreAuthorize(Permissions.TASK_MANAGER)
    public TaskResponse assign(@PathVariable Long id, @Valid @RequestBody AssignTaskRequest request) {
        return taskService.assign(id, request.developerId());
    }

    /** Chooses the developer automatically (skills + availability + current load). */
    @PostMapping("/tasks/{id}/auto-assign")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public TaskResponse autoAssign(@PathVariable Long id) {
        return taskService.autoAssign(id);
    }

    @DeleteMapping("/tasks/{id}/assignee")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public TaskResponse unassign(@PathVariable Long id) {
        return taskService.unassign(id);
    }
}
