package com.app.gestionprojetsagile.domain;

import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SprintBacklogTest {

    @Test
    void closingRecordsVelocityAndReturnsUnfinishedStoriesToTheBacklog() {
        ProductBacklog backlog = TestData.backlog();
        SprintBacklog sprint = TestData.sprint(backlog, LocalDate.now(), LocalDate.now().plusDays(10));
        UserStory done = TestData.story(backlog, "done", 1, 1, 1, 5, MoscowPriority.MUST_HAVE);
        UserStory unfinished = TestData.story(backlog, "todo", 1, 1, 1, 3, MoscowPriority.MUST_HAVE);
        done.moveToSprint(sprint);
        unfinished.moveToSprint(sprint);
        sprint.getUserStories().add(done);
        sprint.getUserStories().add(unfinished);
        done.changeStatus(Status.IN_PROGRESS);
        done.changeStatus(Status.DONE);

        sprint.start();
        sprint.close();

        assertThat(sprint.getStatus()).isEqualTo(SprintStatus.CLOSED);
        assertThat(sprint.getCommittedPoints()).isEqualTo(8);
        assertThat(sprint.getCompletedPoints()).isEqualTo(5);
        assertThat(sprint.getUserStories()).containsExactly(done);
        assertThat(unfinished.getSprintBacklog()).isNull();
    }

    @Test
    void cannotCloseAPlannedSprint() {
        SprintBacklog sprint = TestData.sprint(TestData.backlog(), LocalDate.now(), LocalDate.now().plusDays(10));

        assertThatThrownBy(sprint::close).isInstanceOf(BusinessRuleException.class);
    }
}
