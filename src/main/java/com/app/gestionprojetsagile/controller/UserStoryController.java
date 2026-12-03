package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.request.AcceptanceCriterionRequest;
import com.app.gestionprojetsagile.dto.request.CriterionSatisfactionRequest;
import com.app.gestionprojetsagile.dto.request.PriorityUpdateRequest;
import com.app.gestionprojetsagile.dto.request.StatusUpdateRequest;
import com.app.gestionprojetsagile.dto.request.UserStoryFilter;
import com.app.gestionprojetsagile.dto.request.UserStoryRequest;
import com.app.gestionprojetsagile.dto.response.PageResponse;
import com.app.gestionprojetsagile.dto.response.PrioritizationResult;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.service.facade.AcceptanceCriteriaService;
import com.app.gestionprojetsagile.service.facade.PrioritizationService;
import com.app.gestionprojetsagile.service.facade.UserStoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User Stories")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserStoryController {

    private final UserStoryService userStoryService;
    private final PrioritizationService prioritizationService;
    private final AcceptanceCriteriaService acceptanceCriteriaService;

    // ---------------------------------------------------------------- Product Backlog

    @PostMapping("/backlogs/{backlogId}/user-stories")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse create(@PathVariable Long backlogId, @Valid @RequestBody UserStoryRequest request) {
        return userStoryService.create(backlogId, request);
    }

    /**
     * Product Backlog: list with filters, sorting (?sort=storyPoints,desc) and pagination.
     * Sorted by priority (rank) by default.
     */
    @GetMapping("/backlogs/{backlogId}/user-stories")
    public PageResponse<UserStoryResponse> search(@PathVariable Long backlogId,
                                                  @RequestParam(required = false) Status status,
                                                  @RequestParam(required = false) Long epicId,
                                                  @RequestParam(required = false) MoscowPriority moscow,
                                                  @RequestParam(required = false) Long sprintId,
                                                  @RequestParam(required = false) Boolean unplanned,
                                                  @RequestParam(required = false) String search,
                                                  @PageableDefault(size = 20, sort = "priority") Pageable pageable) {
        var filter = new UserStoryFilter(status, epicId, moscow, sprintId, unplanned, search);
        return PageResponse.from(userStoryService.search(backlogId, filter, pageable));
    }

    /** Re-ranks the backlog with MOSCOW, VALUE_EFFORT or WSJF. */
    @PostMapping("/backlogs/{backlogId}/prioritize")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public PrioritizationResult prioritize(@PathVariable Long backlogId,
                                           @RequestParam PrioritizationTechnique technique) {
        return prioritizationService.prioritize(backlogId, technique);
    }

    // ---------------------------------------------------------------- one User Story

    @GetMapping("/user-stories/{id}")
    public UserStoryResponse findById(@PathVariable Long id) {
        return userStoryService.findById(id);
    }

    @PutMapping("/user-stories/{id}")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse update(@PathVariable Long id, @Valid @RequestBody UserStoryRequest request) {
        return userStoryService.update(id, request);
    }

    @DeleteMapping("/user-stories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public void delete(@PathVariable Long id) {
        userStoryService.delete(id);
    }

    /** Every role can update the progress of a story (developers included). */
    @PatchMapping("/user-stories/{id}/status")
    public UserStoryResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return userStoryService.changeStatus(id, request.status());
    }

    @PatchMapping("/user-stories/{id}/priority")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse changePriority(@PathVariable Long id, @Valid @RequestBody PriorityUpdateRequest request) {
        return prioritizationService.moveToRank(id, request.priority());
    }

    @PutMapping("/user-stories/{id}/epic/{epicId}")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse linkToEpic(@PathVariable Long id, @PathVariable Long epicId) {
        return userStoryService.linkToEpic(id, epicId);
    }

    @DeleteMapping("/user-stories/{id}/epic")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse unlinkEpic(@PathVariable Long id) {
        return userStoryService.linkToEpic(id, null);
    }

    // ---------------------------------------------------------------- acceptance criteria

    @PostMapping("/user-stories/{id}/acceptance-criteria")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse addCriterion(@PathVariable Long id,
                                          @Valid @RequestBody AcceptanceCriterionRequest request) {
        return acceptanceCriteriaService.add(id, request.description());
    }

    @PatchMapping("/user-stories/{id}/acceptance-criteria/{index}")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse validateCriterion(@PathVariable Long id, @PathVariable int index,
                                               @Valid @RequestBody CriterionSatisfactionRequest request) {
        return acceptanceCriteriaService.setSatisfied(id, index, request.satisfied());
    }

    @DeleteMapping("/user-stories/{id}/acceptance-criteria/{index}")
    @PreAuthorize(Permissions.PRODUCT_OWNER)
    public UserStoryResponse removeCriterion(@PathVariable Long id, @PathVariable int index) {
        return acceptanceCriteriaService.remove(id, index);
    }
}
