package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.response.PrioritizationResult;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;

public interface PrioritizationService {

    /** Re-ranks the whole Product Backlog with the chosen technique (MoSCoW, Valeur/Effort, WSJF). */
    PrioritizationResult prioritize(Long productBacklogId, PrioritizationTechnique technique);

    /** Manually moves one story to a new rank (drag and drop in the backlog). */
    UserStoryResponse moveToRank(Long userStoryId, int newRank);
}
