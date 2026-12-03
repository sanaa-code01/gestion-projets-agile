package com.app.gestionprojetsagile.domain;

import com.app.gestionprojetsagile.entity.AcceptanceCriterion;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserStoryTest {

    private final ProductBacklog backlog = TestData.backlog();

    @Test
    void cannotBeDoneWhileATaskIsNotDone() {
        UserStory us = TestData.story(backlog, "US");
        TestData.task(us, null);
        us.changeStatus(Status.IN_PROGRESS);

        assertThatThrownBy(() -> us.changeStatus(Status.DONE)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void cannotBeDoneWhileAnAcceptanceCriterionIsNotSatisfied() {
        UserStory us = TestData.story(backlog, "US");
        us.getAcceptanceCriteria().add(new AcceptanceCriterion("Le PDF est généré", false));
        us.changeStatus(Status.IN_PROGRESS);

        assertThatThrownBy(() -> us.changeStatus(Status.DONE)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void doneWhenDefinitionOfDoneIsMet() {
        UserStory us = TestData.story(backlog, "US");
        Task task = TestData.task(us, null);
        task.changeStatus(Status.IN_PROGRESS);
        task.changeStatus(Status.DONE);
        us.getAcceptanceCriteria().add(new AcceptanceCriterion("ok", true));

        us.changeStatus(Status.IN_PROGRESS);
        us.changeStatus(Status.DONE);

        assertThat(us.getStatus()).isEqualTo(Status.DONE);
        assertThat(us.getCompletedAt()).isNotNull();
    }

    @Test
    void cannotMoveToASprintOfAnotherBacklog() {
        UserStory us = TestData.story(backlog, "US");
        SprintBacklog otherSprint = TestData.sprint(TestData.backlog(), LocalDate.now(), LocalDate.now().plusDays(14));

        assertThatThrownBy(() -> us.moveToSprint(otherSprint)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void cannotDependOnItself() {
        UserStory us = TestData.story(backlog, "US");

        assertThatThrownBy(() -> us.addDependency(us)).isInstanceOf(BusinessRuleException.class);
    }
}
