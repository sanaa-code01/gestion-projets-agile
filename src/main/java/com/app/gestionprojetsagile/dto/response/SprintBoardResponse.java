package com.app.gestionprojetsagile.dto.response;

import java.util.List;

/**
 * Sprint Backlog view: selected stories and the state of their tasks.
 */
public record SprintBoardResponse(SprintResponse sprint, List<StoryWithTasks> userStories) {

    public record StoryWithTasks(UserStoryResponse userStory, List<TaskResponse> tasks) {
    }
}
