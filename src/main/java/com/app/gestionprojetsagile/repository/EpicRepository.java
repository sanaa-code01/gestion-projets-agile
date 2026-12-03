package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.entity.Epic;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EpicRepository extends JpaRepository<Epic, Long> {

    List<Epic> findByProductBacklogId(Long productBacklogId);

    default Epic getOrThrow(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Epic", id));
    }
}
