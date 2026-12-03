package com.app.gestionprojetsagile.service;

import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.exception.BusinessRuleException;
import com.app.gestionprojetsagile.mapper.SprintBacklogMapper;
import com.app.gestionprojetsagile.mapper.TaskMapper;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.SprintBacklogRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.service.impl.SprintBacklogServiceImpl;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SprintBacklogServiceImplTest {

    @Mock
    private SprintBacklogRepository sprintRepository;
    @Mock
    private ProductBacklogRepository productBacklogRepository;
    @Mock
    private UserStoryRepository userStoryRepository;

    private SprintBacklogServiceImpl service;
    private ProductBacklog backlog;
    private SprintBacklog sprint;

    @BeforeEach
    void setUp() {
        service = new SprintBacklogServiceImpl(sprintRepository, productBacklogRepository, userStoryRepository,
                new SprintBacklogMapper(), new UserStoryMapper(), new TaskMapper());
        backlog = TestData.backlog();
        sprint = TestData.sprint(backlog, LocalDate.now(), LocalDate.now().plusDays(14));
    }

    @Test
    void addsSelectedStoriesFromTheProductBacklog() {
        UserStory us = TestData.story(backlog, "US", 1, 1, 1, 5, null);
        when(sprintRepository.getOrThrow(sprint.getId())).thenReturn(sprint);
        when(userStoryRepository.getOrThrow(us.getId())).thenReturn(us);

        var response = service.addUserStories(sprint.getId(), List.of(us.getId()));

        assertThat(us.getSprintBacklog()).isSameAs(sprint);
        assertThat(response.userStoryCount()).isEqualTo(1);
        assertThat(response.totalPoints()).isEqualTo(5);
    }

    @Test
    void cannotStartTwoSprintsAtTheSameTime() {
        sprint.getUserStories().add(TestData.story(backlog, "US"));
        when(sprintRepository.getOrThrow(sprint.getId())).thenReturn(sprint);
        when(sprintRepository.existsByProductBacklogIdAndStatus(backlog.getId(), SprintStatus.ACTIVE))
                .thenReturn(true);

        assertThatThrownBy(() -> service.start(sprint.getId())).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void cannotStartAnEmptySprint() {
        when(sprintRepository.getOrThrow(sprint.getId())).thenReturn(sprint);
        when(sprintRepository.existsByProductBacklogIdAndStatus(backlog.getId(), SprintStatus.ACTIVE))
                .thenReturn(false);

        assertThatThrownBy(() -> service.start(sprint.getId())).isInstanceOf(BusinessRuleException.class);
    }
}
