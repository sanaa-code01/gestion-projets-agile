package com.app.gestionprojetsagile.domain;

import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.enums.Status;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatusTest {

    @Test
    void workflowAllowsNormalProgress() {
        assertThat(Status.TODO.canTransitionTo(Status.IN_PROGRESS)).isTrue();
        assertThat(Status.IN_PROGRESS.canTransitionTo(Status.DONE)).isTrue();
        assertThat(Status.DONE.canTransitionTo(Status.IN_PROGRESS)).isTrue();
    }

    @Test
    void workflowForbidsSkippingInProgress() {
        assertThat(Status.TODO.canTransitionTo(Status.DONE)).isFalse();
        assertThat(Status.DONE.canTransitionTo(Status.TODO)).isFalse();
    }

    @Test
    void sprintLifecycleIsPlannedActiveClosed() {
        assertThat(SprintStatus.PLANNED.canTransitionTo(SprintStatus.ACTIVE)).isTrue();
        assertThat(SprintStatus.ACTIVE.canTransitionTo(SprintStatus.CLOSED)).isTrue();
        assertThat(SprintStatus.PLANNED.canTransitionTo(SprintStatus.CLOSED)).isFalse();
        assertThat(SprintStatus.CLOSED.canTransitionTo(SprintStatus.ACTIVE)).isFalse();
    }
}
