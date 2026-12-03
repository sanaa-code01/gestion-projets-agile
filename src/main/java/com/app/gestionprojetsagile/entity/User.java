package com.app.gestionprojetsagile.entity;

import com.app.gestionprojetsagile.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Application user: Product Owner, Scrum Master or Developer.
 * <p>
 * Skills and capacity are used to assign tasks to developers
 * "en fonction de leur disponibilité et de leurs compétences".
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {

    public static final int DEFAULT_MAX_ACTIVE_TASKS = 5;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Technical skills, e.g. "java", "angular", "sql". Stored in lower case. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_skills", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "skill", length = 50)
    private Set<String> skills = new HashSet<>();

    /** false when the developer is unavailable (leave, other project...). */
    @Column(nullable = false)
    private boolean available = true;

    /** Maximum number of tasks the developer can have in progress / to do at the same time. */
    @Column(nullable = false)
    private int maxActiveTasks = DEFAULT_MAX_ACTIVE_TASKS;

    public User(String username, String email, String password, String fullName, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public boolean hasSkill(String skill) {
        return skill == null || skill.isBlank() || skills.contains(skill.trim().toLowerCase());
    }
}
