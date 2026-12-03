package com.app.gestionprojetsagile.mapper;

import com.app.gestionprojetsagile.dto.response.ProductBacklogResponse;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import org.springframework.stereotype.Component;

@Component
public class ProductBacklogMapper {

    public ProductBacklogResponse toResponse(ProductBacklog backlog) {
        return new ProductBacklogResponse(
                backlog.getId(),
                backlog.getName(),
                backlog.getDescription(),
                backlog.getOwner() != null ? backlog.getOwner().getUsername() : null,
                backlog.getEpics().size(),
                backlog.getUserStories().size(),
                backlog.getSprints().size(),
                backlog.getCreatedAt());
    }
}
