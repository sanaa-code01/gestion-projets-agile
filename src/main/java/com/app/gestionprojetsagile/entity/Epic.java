package com.app.gestionprojetsagile.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "epics", indexes = @Index(name = "idx_epic_backlog", columnList = "product_backlog_id"))
@Getter
@Setter
@NoArgsConstructor
public class Epic extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id", nullable = false)
    private ProductBacklog productBacklog;

    /** Deleting an Epic does not delete its stories: they are simply unlinked (see EpicServiceImpl). */
    @OneToMany(mappedBy = "epic")
    private List<UserStory> userStories = new ArrayList<>();

    public Epic(String title, String description, ProductBacklog productBacklog) {
        this.title = title;
        this.description = description;
        this.productBacklog = productBacklog;
    }
}
