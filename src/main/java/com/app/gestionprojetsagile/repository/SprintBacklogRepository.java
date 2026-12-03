package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {

    List<SprintBacklog> findByProductBacklogIdOrderByStartDateAsc(Long productBacklogId);

    List<SprintBacklog> findByStatus(SprintStatus status);

    boolean existsByProductBacklogIdAndStatus(Long productBacklogId, SprintStatus status);

    default SprintBacklog getOrThrow(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Sprint", id));
    }
}
