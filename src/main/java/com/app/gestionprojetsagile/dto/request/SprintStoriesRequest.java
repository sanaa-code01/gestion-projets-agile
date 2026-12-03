package com.app.gestionprojetsagile.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Ids of the User Stories to add to (or remove from) a sprint. */
public record SprintStoriesRequest(@NotEmpty List<Long> userStoryIds) {
}
