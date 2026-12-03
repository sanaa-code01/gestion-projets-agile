package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.PrioritizationTechnique;

import java.util.List;

public record PrioritizationResult(Long productBacklogId, PrioritizationTechnique technique,
                                   List<UserStoryResponse> orderedUserStories) {
}
