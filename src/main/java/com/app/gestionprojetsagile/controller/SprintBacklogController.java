package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.request.SprintRequest;
import com.app.gestionprojetsagile.dto.request.SprintStoriesRequest;
import com.app.gestionprojetsagile.dto.response.SprintBoardResponse;
import com.app.gestionprojetsagile.dto.response.SprintResponse;
import com.app.gestionprojetsagile.service.facade.SprintBacklogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Sprints")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SprintBacklogController {

    private final SprintBacklogService sprintService;

    @PostMapping("/backlogs/{backlogId}/sprints")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public SprintResponse create(@PathVariable Long backlogId, @Valid @RequestBody SprintRequest request) {
        return sprintService.create(backlogId, request);
    }

    @GetMapping("/backlogs/{backlogId}/sprints")
    public List<SprintResponse> findByBacklog(@PathVariable Long backlogId) {
        return sprintService.findByProductBacklog(backlogId);
    }

    @GetMapping("/sprints/{id}")
    public SprintResponse findById(@PathVariable Long id) {
        return sprintService.findById(id);
    }

    /** Sprint Backlog: stories of the sprint and the state of their tasks. */
    @GetMapping("/sprints/{id}/board")
    public SprintBoardResponse board(@PathVariable Long id) {
        return sprintService.getBoard(id);
    }

    @PutMapping("/sprints/{id}")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public SprintResponse update(@PathVariable Long id, @Valid @RequestBody SprintRequest request) {
        return sprintService.update(id, request);
    }

    @DeleteMapping("/sprints/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public void delete(@PathVariable Long id) {
        sprintService.delete(id);
    }

    @PostMapping("/sprints/{id}/user-stories")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public SprintResponse addUserStories(@PathVariable Long id, @Valid @RequestBody SprintStoriesRequest request) {
        return sprintService.addUserStories(id, request.userStoryIds());
    }

    @DeleteMapping("/sprints/{id}/user-stories/{userStoryId}")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public SprintResponse removeUserStory(@PathVariable Long id, @PathVariable Long userStoryId) {
        return sprintService.removeUserStory(id, userStoryId);
    }

    @PostMapping("/sprints/{id}/start")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public SprintResponse start(@PathVariable Long id) {
        return sprintService.start(id);
    }

    @PostMapping("/sprints/{id}/close")
    @PreAuthorize(Permissions.SCRUM_MASTER)
    public SprintResponse close(@PathVariable Long id) {
        return sprintService.close(id);
    }
}
