package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.dto.request.UserStoryFilter;
import com.app.gestionprojetsagile.entity.UserStory;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>Specification pattern</b>: builds the dynamic WHERE clause of the backlog search
 * (filter by status, epic, MoSCoW, sprint, text) in the database, so filtering and
 * paging stay fast even with many User Stories.
 */
public final class UserStorySpecifications {

    private UserStorySpecifications() {
    }

    public static Specification<UserStory> matching(Long productBacklogId, UserStoryFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("productBacklog").get("id"), productBacklogId));

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.epicId() != null) {
                predicates.add(cb.equal(root.get("epic").get("id"), filter.epicId()));
            }
            if (filter.moscow() != null) {
                predicates.add(cb.equal(root.get("moscow"), filter.moscow()));
            }
            if (filter.sprintId() != null) {
                predicates.add(cb.equal(root.get("sprintBacklog").get("id"), filter.sprintId()));
            }
            if (Boolean.TRUE.equals(filter.unplanned())) {
                predicates.add(cb.isNull(root.get("sprintBacklog")));
            }
            if (filter.search() != null && !filter.search().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")),
                        "%" + filter.search().trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
