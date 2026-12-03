package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.request.ProductBacklogRequest;
import com.app.gestionprojetsagile.dto.response.PageResponse;
import com.app.gestionprojetsagile.dto.response.ProductBacklogResponse;
import com.app.gestionprojetsagile.service.facade.ProductBacklogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Product Backlogs")
@RestController
@RequestMapping("/api/backlogs")
@RequiredArgsConstructor
public class ProductBacklogController {

    private final ProductBacklogService productBacklogService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public ProductBacklogResponse create(@Valid @RequestBody ProductBacklogRequest request) {
        return productBacklogService.create(request);
    }

    @GetMapping
    public PageResponse<ProductBacklogResponse> findAll(@PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return PageResponse.from(productBacklogService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ProductBacklogResponse findById(@PathVariable Long id) {
        return productBacklogService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public ProductBacklogResponse update(@PathVariable Long id, @Valid @RequestBody ProductBacklogRequest request) {
        return productBacklogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public void delete(@PathVariable Long id) {
        productBacklogService.delete(id);
    }
}
