package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.Status;

import java.util.List;
import java.util.Map;

/**
 * Personal dashboard ("Reporting personnalisé"): content depends on the user's role.
 */
public record DashboardResponse(UserResponse user,
                                Map<Status, Long> myTasksByStatus,
                                List<TaskResponse> myOpenTasks,
                                List<SprintProgressResponse> activeSprints,
                                List<BacklogStats> myBacklogs) {

    public record BacklogStats(Long productBacklogId, String name, long totalStories,
                               long todoStories, long inProgressStories, long doneStories) {
    }
}
