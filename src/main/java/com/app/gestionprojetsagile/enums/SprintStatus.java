package com.app.gestionprojetsagile.enums;

/**
 * Life cycle of a sprint (State pattern): PLANNED -> ACTIVE -> CLOSED.
 */
public enum SprintStatus {
    PLANNED,
    ACTIVE,
    CLOSED;

    public boolean canTransitionTo(SprintStatus target) {
        return switch (this) {
            case PLANNED -> target == ACTIVE;
            case ACTIVE -> target == CLOSED;
            case CLOSED -> false;
        };
    }

    /** User Stories can be added/removed only before the sprint is closed. */
    public boolean isEditable() {
        return this != CLOSED;
    }
}
