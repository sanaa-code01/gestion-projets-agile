package com.app.gestionprojetsagile.event;

import com.app.gestionprojetsagile.enums.Status;

/**
 * Domain event published when a task changes status (<b>Observer pattern</b>,
 * implemented with Spring's ApplicationEventPublisher).
 * TaskService does not need to know who reacts to it (low coupling).
 */
public record TaskStatusChangedEvent(Long taskId, Long userStoryId, Status oldStatus, Status newStatus) {
}
