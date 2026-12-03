package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.request.ProductBacklogRequest;
import com.app.gestionprojetsagile.dto.response.ProductBacklogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductBacklogService {

    ProductBacklogResponse create(ProductBacklogRequest request);

    ProductBacklogResponse update(Long id, ProductBacklogRequest request);

    void delete(Long id);

    ProductBacklogResponse findById(Long id);

    Page<ProductBacklogResponse> findAll(Pageable pageable);
}
