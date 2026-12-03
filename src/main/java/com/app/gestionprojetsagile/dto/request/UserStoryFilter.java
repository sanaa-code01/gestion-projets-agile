package com.app.gestionprojetsagile.dto.request;

import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.Status;

/**
 * Optional filters for the Product Backlog list. Every null field is ignored.
 *
 * @param unplanned true = only stories not yet in a sprint
 * @param search    text searched in the title
 */
public record UserStoryFilter(Status status, Long epicId, MoscowPriority moscow, Long sprintId,
                              Boolean unplanned, String search) {

    public static UserStoryFilter none() {
        return new UserStoryFilter(null, null, null, null, null, null);
    }
}
