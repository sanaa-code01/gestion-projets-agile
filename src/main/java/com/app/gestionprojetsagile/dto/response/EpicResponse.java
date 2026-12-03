package com.app.gestionprojetsagile.dto.response;

public record EpicResponse(Long id, String title, String description, Long productBacklogId,
                           int userStoryCount, long doneUserStoryCount, int totalStoryPoints) {
}
