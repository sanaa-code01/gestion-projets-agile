package com.app.gestionprojetsagile.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Workflow status of a User Story or a Task.
 * <p>
 * <b>State pattern (enum-based)</b>: each state knows which states it may move to,
 * so the transition rules live in one place instead of being spread across services.
 * <pre>
 *   TODO  -->  IN_PROGRESS  -->  DONE
 *              ^    |            |
 *              |    v            | (re-open)
 *              TODO <----------- IN_PROGRESS
 * </pre>
 */
public enum Status {
    TODO {
        @Override
        public Set<Status> nextStates() {
            return EnumSet.of(IN_PROGRESS);
        }
    },
    IN_PROGRESS {
        @Override
        public Set<Status> nextStates() {
            return EnumSet.of(TODO, DONE);
        }
    },
    DONE {
        @Override
        public Set<Status> nextStates() {
            return EnumSet.of(IN_PROGRESS);
        }
    };

    public abstract Set<Status> nextStates();

    public boolean canTransitionTo(Status target) {
        return target == this || nextStates().contains(target);
    }
}
