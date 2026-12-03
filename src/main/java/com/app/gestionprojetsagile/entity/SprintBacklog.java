package com.app.gestionprojetsagile.entity;

import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Sprint Backlog (Sprint 1, Sprint 2 ...): the User Stories selected from the
 * Product Backlog for one sprint, and through them their Tasks.
 */
@Entity
@Table(name = "sprint_backlogs", indexes = @Index(name = "idx_sprint_backlog", columnList = "product_backlog_id"))
@Getter
@Setter
@NoArgsConstructor
public class SprintBacklog extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String goal;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SprintStatus status = SprintStatus.PLANNED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id", nullable = false)
    private ProductBacklog productBacklog;

    @OneToMany(mappedBy = "sprintBacklog")
    private List<UserStory> userStories = new ArrayList<>();

    // Snapshot taken when the sprint is closed (sprint history / velocity)
    private Integer committedPoints;
    private Integer completedPoints;
    private LocalDateTime closedAt;

    public SprintBacklog(String name, String goal, LocalDate startDate, LocalDate endDate,
                         ProductBacklog productBacklog) {
        this.name = name;
        this.goal = goal;
        this.startDate = startDate;
        this.endDate = endDate;
        this.productBacklog = productBacklog;
    }

    /** Tasks of the sprint = tasks of the selected User Stories. */
    public List<Task> getTasks() {
        return userStories.stream().flatMap(us -> us.getTasks().stream()).toList();
    }

    public int totalPoints() {
        return userStories.stream().mapToInt(UserStory::getStoryPoints).sum();
    }

    public void start() {
        transitionTo(SprintStatus.ACTIVE);
    }

    /**
     * Closes the sprint: records the velocity, then sends unfinished stories
     * back to the Product Backlog (Scrum rule).
     */
    public void close() {
        transitionTo(SprintStatus.CLOSED);
        this.committedPoints = totalPoints();
        this.completedPoints = userStories.stream()
                .filter(us -> us.getStatus() == Status.DONE)
                .mapToInt(UserStory::getStoryPoints).sum();
        this.closedAt = LocalDateTime.now();
        List<UserStory> unfinished = userStories.stream()
                .filter(us -> us.getStatus() != Status.DONE)
                .toList();
        unfinished.forEach(UserStory::returnToProductBacklog);
        userStories.removeAll(unfinished);
    }

    private void transitionTo(SprintStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessRuleException("Transition de sprint interdite : " + status + " -> " + target);
        }
        this.status = target;
    }
}
