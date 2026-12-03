package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.request.ProductBacklogRequest;
import com.app.gestionprojetsagile.dto.response.ProductBacklogResponse;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.mapper.ProductBacklogMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.security.CurrentUserProvider;
import com.app.gestionprojetsagile.service.facade.ProductBacklogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductBacklogServiceImpl implements ProductBacklogService {

    private final ProductBacklogRepository productBacklogRepository;
    private final CurrentUserProvider currentUserProvider;
    private final ProductBacklogMapper mapper;

    @Override
    @Transactional
    public ProductBacklogResponse create(ProductBacklogRequest request) {
        ProductBacklog backlog = new ProductBacklog(request.name(), request.description(),
                currentUserProvider.getCurrentUser());
        return mapper.toResponse(productBacklogRepository.save(backlog));
    }

    @Override
    @Transactional
    public ProductBacklogResponse update(Long id, ProductBacklogRequest request) {
        ProductBacklog backlog = productBacklogRepository.getOrThrow(id);
        backlog.setName(request.name());
        backlog.setDescription(request.description());
        return mapper.toResponse(backlog);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ProductBacklog backlog = productBacklogRepository.getOrThrow(id);
        // break the links between stories, epics and sprints first, so the cascade
        // delete never violates a foreign key (updates run before deletes in Hibernate)
        backlog.getUserStories().forEach(us -> {
            us.setEpic(null);
            us.setSprintBacklog(null);
            us.getDependsOn().clear();
        });
        productBacklogRepository.delete(backlog);
    }

    @Override
    public ProductBacklogResponse findById(Long id) {
        return mapper.toResponse(productBacklogRepository.getOrThrow(id));
    }

    @Override
    public Page<ProductBacklogResponse> findAll(Pageable pageable) {
        return productBacklogRepository.findAll(pageable).map(mapper::toResponse);
    }
}
