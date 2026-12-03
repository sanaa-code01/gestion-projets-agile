package com.app.gestionprojetsagile.service;

import com.app.gestionprojetsagile.dto.response.BurndownResponse;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.mapper.TaskMapper;
import com.app.gestionprojetsagile.mapper.UserMapper;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.SprintBacklogRepository;
import com.app.gestionprojetsagile.repository.TaskRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.security.CurrentUserProvider;
import com.app.gestionprojetsagile.service.impl.ReportServiceImpl;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 5);

    @Mock
    private SprintBacklogRepository sprintRepository;
    @Mock
    private ProductBacklogRepository productBacklogRepository;
    @Mock
    private UserStoryRepository userStoryRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private CurrentUserProvider currentUserProvider;

    @Test
    void burndownShowsIdealAndActualRemainingPoints() {
        // today = day 2 of a 4-day sprint
        Clock clock = Clock.fixed(START.plusDays(2).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        var service = new ReportServiceImpl(sprintRepository, productBacklogRepository, userStoryRepository,
                taskRepository, currentUserProvider, new UserStoryMapper(), new TaskMapper(), new UserMapper(), clock);

        ProductBacklog backlog = TestData.backlog();
        SprintBacklog sprint = TestData.sprint(backlog, START, START.plusDays(4));
        UserStory done = TestData.story(backlog, "done", 1, 1, 1, 5, null);
        UserStory open = TestData.story(backlog, "open", 1, 1, 1, 3, null);
        done.moveToSprint(sprint);
        open.moveToSprint(sprint);
        sprint.getUserStories().add(done);
        sprint.getUserStories().add(open);
        done.changeStatus(Status.IN_PROGRESS);
        done.changeStatus(Status.DONE);
        done.setCompletedAt(START.plusDays(1).atTime(15, 0));
        when(sprintRepository.getOrThrow(sprint.getId())).thenReturn(sprint);

        BurndownResponse burndown = service.burndown(sprint.getId());

        assertThat(burndown.totalPoints()).isEqualTo(8);
        assertThat(burndown.points()).hasSize(5);
        assertThat(burndown.points().get(0).idealRemaining()).isEqualTo(8.0);
        assertThat(burndown.points().get(4).idealRemaining()).isEqualTo(0.0);
        assertThat(burndown.points().get(0).actualRemaining()).isEqualTo(8);
        assertThat(burndown.points().get(1).actualRemaining()).isEqualTo(3);
        assertThat(burndown.points().get(3).actualRemaining()).isNull(); // future
    }
}
