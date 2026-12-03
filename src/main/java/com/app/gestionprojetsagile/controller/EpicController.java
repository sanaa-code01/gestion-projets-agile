package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.request.EpicRequest;
import com.app.gestionprojetsagile.dto.response.EpicResponse;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.service.facade.EpicService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Epics")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EpicController {

    private final EpicService epicService;

    @PostMapping("/backlogs/{backlogId}/epics")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public EpicResponse create(@PathVariable Long backlogId, @Valid @RequestBody EpicRequest request) {
        return epicService.create(backlogId, request);
    }

    @GetMapping("/backlogs/{backlogId}/epics")
    public List<EpicResponse> findByBacklog(@PathVariable Long backlogId) {
        return epicService.findByProductBacklog(backlogId);
    }

    @GetMapping("/epics/{id}")
    public EpicResponse findById(@PathVariable Long id) {
        return epicService.findById(id);
    }

    @GetMapping("/epics/{id}/user-stories")
    public List<UserStoryResponse> userStories(@PathVariable Long id) {
        return epicService.findUserStories(id);
    }

    @PutMapping("/epics/{id}")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public EpicResponse update(@PathVariable Long id, @Valid @RequestBody EpicRequest request) {
        return epicService.update(id, request);
    }

    @DeleteMapping("/epics/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public void delete(@PathVariable Long id) {
        epicService.delete(id);
    }
}
