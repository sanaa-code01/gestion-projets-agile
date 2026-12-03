package com.app.gestionprojetsagile.event;

import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer: keeps the User Story status in sync with its tasks.
 * <ul>
 *   <li>first task started            -> story TODO becomes IN_PROGRESS</li>
 *   <li>all tasks done + criteria met -> story becomes DONE</li>
 *   <li>a task re-opened              -> a DONE story goes back to IN_PROGRESS</li>
 * </ul>
 * Runs synchronously, inside the transaction of the task update.
 */
@Slf4j
@Component
public class UserStoryProgressListener {

    private final UserStoryRepository userStoryRepository;

    public UserStoryProgressListener(UserStoryRepository userStoryRepository) {
        this.userStoryRepository = userStoryRepository;
    }

    @EventListener
    public void onTaskStatusChanged(TaskStatusChangedEvent event) {
        userStoryRepository.findById(event.userStoryId()).ifPresent(story -> synchronize(story, event));
    }

    void synchronize(UserStory story, TaskStatusChangedEvent event) {
        Status newTaskStatus = event.newStatus();

        if (story.getStatus() == Status.TODO && newTaskStatus != Status.TODO) {
            story.changeStatus(Status.IN_PROGRESS);
        }
        if (story.getStatus() == Status.DONE && newTaskStatus != Status.DONE) {
            story.changeStatus(Status.IN_PROGRESS);
        }
        if (story.getStatus() == Status.IN_PROGRESS && story.isDefinitionOfDoneMet()) {
            story.changeStatus(Status.DONE);
            log.info("User Story {} automatically completed", story.getId());
        }
    }
}
