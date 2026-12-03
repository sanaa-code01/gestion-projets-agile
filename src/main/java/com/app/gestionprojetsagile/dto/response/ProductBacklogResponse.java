package com.app.gestionprojetsagile.dto.response;

import java.time.LocalDateTime;

public record ProductBacklogResponse(Long id, String name, String description, String ownerUsername,
                                     int epicCount, int userStoryCount, int sprintCount,
                                     LocalDateTime createdAt) {
}
