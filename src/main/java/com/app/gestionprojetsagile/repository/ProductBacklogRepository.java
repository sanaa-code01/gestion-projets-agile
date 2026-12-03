package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {

    List<ProductBacklog> findByOwnerId(Long ownerId);

    default ProductBacklog getOrThrow(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Product Backlog", id));
    }
}
