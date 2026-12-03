package com.app.gestionprojetsagile.service;

import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.event.TaskStatusChangedEvent;
import com.app.gestionprojetsagile.event.UserStoryProgressListener;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserStoryProgressListenerTest {

    @Mock
    private UserStoryRepository userStoryRepository;

    @InjectMocks
    private UserStoryProgressListener listener;

    @Test
    void storyStartsWhenItsFirstTaskStarts_andIsDoneWhenAllTasksAreDone() {
        UserStory story = TestData.story(TestData.backlog(), "US");
        Task t1 = TestData.task(story, null);
        Task t2 = TestData.task(story, null);
        when(userStoryRepository.findById(story.getId())).thenReturn(Optional.of(story));

        t1.changeStatus(Status.IN_PROGRESS);
        listener.onTaskStatusChanged(new TaskStatusChangedEvent(t1.getId(), story.getId(), Status.TODO, Status.IN_PROGRESS));
        assertThat(story.getStatus()).isEqualTo(Status.IN_PROGRESS);

        t1.changeStatus(Status.DONE);
        listener.onTaskStatusChanged(new TaskStatusChangedEvent(t1.getId(), story.getId(), Status.IN_PROGRESS, Status.DONE));
        assertThat(story.getStatus()).isEqualTo(Status.IN_PROGRESS); // t2 still to do

        t2.changeStatus(Status.IN_PROGRESS);
        t2.changeStatus(Status.DONE);
        listener.onTaskStatusChanged(new TaskStatusChangedEvent(t2.getId(), story.getId(), Status.IN_PROGRESS, Status.DONE));
        assertThat(story.getStatus()).isEqualTo(Status.DONE);
    }

    @Test
    void doneStoryIsReopenedWhenATaskIsReopened() {
        UserStory story = TestData.story(TestData.backlog(), "US");
        Task task = TestData.task(story, null);
        task.changeStatus(Status.IN_PROGRESS);
        task.changeStatus(Status.DONE);
        story.changeStatus(Status.IN_PROGRESS);
        story.changeStatus(Status.DONE);
        when(userStoryRepository.findById(story.getId())).thenReturn(Optional.of(story));

        task.changeStatus(Status.IN_PROGRESS);
        listener.onTaskStatusChanged(new TaskStatusChangedEvent(task.getId(), story.getId(), Status.DONE, Status.IN_PROGRESS));

        assertThat(story.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }
}
