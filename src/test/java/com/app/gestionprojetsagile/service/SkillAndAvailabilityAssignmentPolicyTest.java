package com.app.gestionprojetsagile.service;

import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.repository.TaskRepository;
import com.app.gestionprojetsagile.service.assignment.SkillAndAvailabilityAssignmentPolicy;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkillAndAvailabilityAssignmentPolicyTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private SkillAndAvailabilityAssignmentPolicy policy;

    private final Task angularTask = TestData.task(TestData.story(TestData.backlog(), "US"), "angular");

    @Test
    void selectsTheLeastLoadedDeveloperHavingTheSkill() {
        User busy = TestData.developer("busy", "angular");
        User free = TestData.developer("free", "angular");
        User javaOnly = TestData.developer("java", "java");
        when(taskRepository.countByAssigneeIdAndStatusNot(busy.getId(), Status.DONE)).thenReturn(3L);
        when(taskRepository.countByAssigneeIdAndStatusNot(free.getId(), Status.DONE)).thenReturn(1L);

        assertThat(policy.selectDeveloper(angularTask, List.of(busy, free, javaOnly))).contains(free);
    }

    @Test
    void ignoresUnavailableDevelopers() {
        User onLeave = TestData.developer("leave", "angular");
        onLeave.setAvailable(false);

        assertThat(policy.selectDeveloper(angularTask, List.of(onLeave))).isEmpty();
    }

    @Test
    void refusesADeveloperAtFullCapacity() {
        User dev = TestData.developer("dev", "angular");
        dev.setMaxActiveTasks(2);
        when(taskRepository.countByAssigneeIdAndStatusNot(dev.getId(), Status.DONE)).thenReturn(2L);

        assertThatThrownBy(() -> policy.checkCanAssign(angularTask, dev)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void refusesADeveloperWithoutTheRequiredSkill() {
        User dev = TestData.developer("dev", "java");

        assertThatThrownBy(() -> policy.checkCanAssign(angularTask, dev)).isInstanceOf(BusinessRuleException.class);
    }
}
