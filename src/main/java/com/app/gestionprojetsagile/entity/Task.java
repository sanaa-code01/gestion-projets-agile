package com.app.gestionprojetsagile.entity;

import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks", indexes = {
        @Index(name = "idx_task_story", columnList = "user_story_id"),
        @Index(name = "idx_task_assignee", columnList = "assignee_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Task extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.TODO;

    /** Optional skill needed to do the task, e.g. "angular". */
    @Column(length = 50)
    private String requiredSkill;

    private Integer estimatedHours;

    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_story_id", nullable = false)
    private UserStory userStory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    public Task(String title, String description, String requiredSkill, Integer estimatedHours) {
        this.title = title;
        this.description = description;
        this.requiredSkill = requiredSkill;
        this.estimatedHours = estimatedHours;
    }

    public void changeStatus(Status target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessRuleException("Transition interdite pour la tâche : " + status + " -> " + target);
        }
        this.status = target;
        this.completedAt = target == Status.DONE ? LocalDateTime.now() : null;
    }
}
