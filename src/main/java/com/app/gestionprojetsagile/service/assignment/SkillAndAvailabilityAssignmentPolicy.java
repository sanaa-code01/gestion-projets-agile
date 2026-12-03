package com.app.gestionprojetsagile.service.assignment;

import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.enums.Role;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.repository.TaskRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Assigns tasks "en fonction de la disponibilité et des compétences":
 * the developer must be available, have the required skill and still have capacity.
 * Among eligible developers, the least loaded one is chosen.
 */
@Component
public class SkillAndAvailabilityAssignmentPolicy implements TaskAssignmentPolicy {

    private final TaskRepository taskRepository;

    public SkillAndAvailabilityAssignmentPolicy(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void checkCanAssign(Task task, User developer) {
        if (developer.getRole() != Role.DEVELOPER) {
            throw new BusinessRuleException("Une tâche ne peut être affectée qu'à un développeur");
        }
        if (!developer.isAvailable()) {
            throw new BusinessRuleException("Le développeur " + developer.getUsername() + " n'est pas disponible");
        }
        if (!developer.hasSkill(task.getRequiredSkill())) {
            throw new BusinessRuleException("Le développeur " + developer.getUsername()
                    + " n'a pas la compétence requise : " + task.getRequiredSkill());
        }
        if (activeTasks(developer) >= developer.getMaxActiveTasks()) {
            throw new BusinessRuleException("Le développeur " + developer.getUsername()
                    + " a atteint sa capacité maximale (" + developer.getMaxActiveTasks() + " tâches)");
        }
    }

    @Override
    public Optional<User> selectDeveloper(Task task, List<User> candidates) {
        record Candidate(User developer, long load) {
        }
        return candidates.stream()
                .filter(dev -> dev.getRole() == Role.DEVELOPER && dev.isAvailable())
                .filter(dev -> dev.hasSkill(task.getRequiredSkill()))
                .map(dev -> new Candidate(dev, activeTasks(dev)))
                .filter(c -> c.load() < c.developer().getMaxActiveTasks())
                .min(Comparator.comparingLong(Candidate::load)
                        .thenComparing(c -> c.developer().getId()))
                .map(Candidate::developer);
    }

    private long activeTasks(User developer) {
        return taskRepository.countByAssigneeIdAndStatusNot(developer.getId(), Status.DONE);
    }
}
