package com.app.gestionprojetsagile.entity;

import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * User Story. Always belongs to a Product Backlog, optionally to an Epic,
 * and can be moved into a Sprint Backlog.
 * <p>
 * Rich domain model: the rules about status changes and sprint moves are
 * enforced here (Information Expert / SRP), not in the controllers.
 */
@Entity
@Table(name = "user_stories", indexes = {
        @Index(name = "idx_us_backlog", columnList = "product_backlog_id"),
        @Index(name = "idx_us_sprint", columnList = "sprint_backlog_id"),
        @Index(name = "idx_us_epic", columnList = "epic_id"),
        @Index(name = "idx_us_status", columnList = "status"),
        @Index(name = "idx_us_priority", columnList = "priority")
})
@Getter
@Setter
@NoArgsConstructor
public class UserStory extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    /** "En tant que ... je veux ... afin de ..." */
    @Column(length = 2000)
    private String description;

    /** Rank in the Product Backlog: 1 = most important. */
    @Column(nullable = false)
    private Integer priority = Integer.MAX_VALUE;

    /** Score computed by the last prioritisation technique applied (MoSCoW, WSJF...). */
    private Double priorityScore;

    // ---- Prioritisation factors (section 4.2 of the specification) ----
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MoscowPriority moscow = MoscowPriority.SHOULD_HAVE;

    /** Valeur métier, 1..10 */
    @Column(nullable = false)
    private int businessValue = 1;

    /** Urgence / time criticality, 1..10 */
    @Column(nullable = false)
    private int urgency = 1;

    /** Réduction de risque / opportunité, 1..10 */
    @Column(nullable = false)
    private int riskReduction = 1;

    /** Complexité / coût in story points (job size). */
    @Column(nullable = false)
    private int storyPoints = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.TODO;

    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "epic_id")
    private Epic epic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id", nullable = false)
    private ProductBacklog productBacklog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_backlog_id")
    private SprintBacklog sprintBacklog;

    @ElementCollection
    @CollectionTable(name = "acceptance_criteria", joinColumns = @JoinColumn(name = "user_story_id"))
    @OrderColumn(name = "criterion_order")
    private List<AcceptanceCriterion> acceptanceCriteria = new ArrayList<>();

    @OneToMany(mappedBy = "userStory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    /** Stories that must be finished before this one ("Dépendances"). */
    @ManyToMany
    @JoinTable(name = "user_story_dependencies",
            joinColumns = @JoinColumn(name = "user_story_id"),
            inverseJoinColumns = @JoinColumn(name = "depends_on_id"))
    private Set<UserStory> dependsOn = new HashSet<>();

    // ------------------------------------------------------------------ behaviour

    /**
     * Changes the status while respecting the workflow and the Definition of Done:
     * a story is DONE only when all its tasks are DONE and all acceptance criteria are satisfied.
     */
    public void changeStatus(Status target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessRuleException(
                    "Transition interdite pour la User Story : " + status + " -> " + target);
        }
        if (target == Status.DONE && !isDefinitionOfDoneMet()) {
            throw new BusinessRuleException(
                    "La User Story ne peut pas passer à DONE : toutes les tâches doivent être terminées "
                            + "et tous les critères d'acceptation satisfaits");
        }
        this.status = target;
        this.completedAt = target == Status.DONE ? LocalDateTime.now() : null;
    }

    public boolean isDefinitionOfDoneMet() {
        return tasks.stream().allMatch(t -> t.getStatus() == Status.DONE)
                && acceptanceCriteria.stream().allMatch(AcceptanceCriterion::isSatisfied);
    }

    public void moveToSprint(SprintBacklog sprint) {
        if (!sprint.getProductBacklog().getId().equals(productBacklog.getId())) {
            throw new BusinessRuleException("La User Story et le sprint doivent appartenir au même Product Backlog");
        }
        if (!sprint.getStatus().isEditable()) {
            throw new BusinessRuleException("Impossible d'ajouter une User Story à un sprint clôturé");
        }
        if (status == Status.DONE) {
            throw new BusinessRuleException("Une User Story terminée ne peut pas être planifiée dans un sprint");
        }
        this.sprintBacklog = sprint;
    }

    public void returnToProductBacklog() {
        this.sprintBacklog = null;
    }

    public void linkToEpic(Epic newEpic) {
        if (newEpic != null && !newEpic.getProductBacklog().getId().equals(productBacklog.getId())) {
            throw new BusinessRuleException("L'Epic doit appartenir au même Product Backlog que la User Story");
        }
        this.epic = newEpic;
    }

    public void addDependency(UserStory other) {
        if (other == this || (getId() != null && getId().equals(other.getId()))) {
            throw new BusinessRuleException("Une User Story ne peut pas dépendre d'elle-même");
        }
        dependsOn.add(other);
    }

    public void addTask(Task task) {
        tasks.add(task);
        task.setUserStory(this);
    }
}
