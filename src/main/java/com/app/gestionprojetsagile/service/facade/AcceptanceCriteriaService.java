package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.response.UserStoryResponse;

public interface AcceptanceCriteriaService {

    UserStoryResponse add(Long userStoryId, String description);

    UserStoryResponse setSatisfied(Long userStoryId, int index, boolean satisfied);

    UserStoryResponse remove(Long userStoryId, int index);
}
