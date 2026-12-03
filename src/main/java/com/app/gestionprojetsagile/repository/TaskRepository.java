package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserStoryId(Long userStoryId);

    List<Task> findByAssigneeId(Long assigneeId);

    /** Number of unfinished tasks of a developer: used to check availability. */
    long countByAssigneeIdAndStatusNot(Long assigneeId, Status status);

    default Task getOrThrow(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Tâche", id));
    }
}
