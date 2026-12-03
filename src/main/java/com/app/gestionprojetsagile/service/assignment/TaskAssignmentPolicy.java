package com.app.gestionprojetsagile.service.assignment;

import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Policy deciding which developer can / should take a task (Strategy pattern).
 * A different policy (round-robin, seniority...) can be plugged in without touching TaskService.
 */
public interface TaskAssignmentPolicy {

    /** Throws BusinessRuleException if the developer cannot take the task. */
    void checkCanAssign(Task task, User developer);

    /** Best developer among the candidates, if any is eligible. */
    Optional<User> selectDeveloper(Task task, List<User> candidates);
}
