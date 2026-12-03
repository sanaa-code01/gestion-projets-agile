package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.TaskRequest;
import com.app.gestionprojetsagile.dto.response.TaskResponse;
import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Role;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.event.TaskStatusChangedEvent;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.mapper.TaskMapper;
import com.app.gestionprojetsagile.repository.TaskRepository;
import com.app.gestionprojetsagile.repository.UserRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.security.CurrentUserProvider;
import com.app.gestionprojetsagile.service.assignment.TaskAssignmentPolicy;
import com.app.gestionprojetsagile.service.facade.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final UserRepository userRepository;
    private final TaskAssignmentPolicy assignmentPolicy;
    private final CurrentUserProvider currentUserProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final TaskMapper mapper;

    @Override
    @Transactional
    public TaskResponse create(Long userStoryId, TaskRequest request) {
        UserStory story = userStoryRepository.getOrThrow(userStoryId);
        if (story.getStatus() == Status.DONE) {
            throw new BusinessRuleException("Impossible d'ajouter une tâche à une User Story terminée");
        }
        Task task = new Task(request.title(), request.description(),
                normalizeSkill(request.requiredSkill()), request.estimatedHours());
        story.addTask(task);
        return mapper.toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = taskRepository.getOrThrow(id);
        checkCanModify(task);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setRequiredSkill(normalizeSkill(request.requiredSkill()));
        task.setEstimatedHours(request.estimatedHours());
        return mapper.toResponse(task);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Task task = taskRepository.getOrThrow(id);
        checkCanModify(task);
        task.getUserStory().getTasks().remove(task); // orphanRemoval deletes it
    }

    @Override
    public TaskResponse findById(Long id) {
        return mapper.toResponse(taskRepository.getOrThrow(id));
    }

    @Override
    public List<TaskResponse> findByUserStory(Long userStoryId) {
        userStoryRepository.getOrThrow(userStoryId);
        return taskRepository.findByUserStoryId(userStoryId).stream().map(mapper::toResponse).toList();
    }

    @Override
    public List<TaskResponse> findMyTasks() {
        User me = currentUserProvider.getCurrentUser();
        return taskRepository.findByAssigneeId(me.getId()).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public TaskResponse changeStatus(Long id, Status status) {
        Task task = taskRepository.getOrThrow(id);
        checkCanModify(task);
        Status oldStatus = task.getStatus();
        task.changeStatus(status);
        if (oldStatus != status) {
            // Observer: the User Story listener updates the story status
            eventPublisher.publishEvent(new TaskStatusChangedEvent(
                    task.getId(), task.getUserStory().getId(), oldStatus, status));
        }
        return mapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse assign(Long id, Long developerId) {
        Task task = taskRepository.getOrThrow(id);
        User developer = userRepository.getOrThrow(developerId);
        assignmentPolicy.checkCanAssign(task, developer);
        task.setAssignee(developer);
        return mapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse autoAssign(Long id) {
        Task task = taskRepository.getOrThrow(id);
        User developer = assignmentPolicy
                .selectDeveloper(task, userRepository.findByRoleAndAvailableTrue(Role.DEVELOPER))
                .orElseThrow(() -> new BusinessRuleException(
                        "Aucun développeur disponible"
                                + (task.getRequiredSkill() != null ? " avec la compétence " + task.getRequiredSkill() : "")));
        task.setAssignee(developer);
        return mapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse unassign(Long id) {
        Task task = taskRepository.getOrThrow(id);
        task.setAssignee(null);
        return mapper.toResponse(task);
    }

    /** A developer cannot modify a task assigned to another developer. */
    private void checkCanModify(Task task) {
        User current = currentUserProvider.getCurrentUser();
        if (current.getRole() == Role.DEVELOPER && task.getAssignee() != null
                && !task.getAssignee().getId().equals(current.getId())) {
            throw new AccessDeniedException("Cette tâche est affectée à un autre développeur");
        }
    }

    private String normalizeSkill(String skill) {
        return skill == null || skill.isBlank() ? null : skill.trim().toLowerCase();
    }
}
